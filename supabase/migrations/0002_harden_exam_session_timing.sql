-- Harden exam timing and answer writes.
-- Students must save answers through the owner-checked RPC; direct table writes
-- are revoked so a client cannot bypass the server-side deadline check.

drop policy if exists "exam_answers_insert_while_active" on public.exam_answers;
drop policy if exists "exam_answers_update_while_active" on public.exam_answers;
revoke insert, update on public.exam_answers from anon, authenticated;

create or replace function public.save_exam_answer(
  p_session_id uuid,
  p_question_id uuid,
  p_selected_answers jsonb,
  p_flagged boolean default false
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  exam public.exam_sessions%rowtype;
  deadline timestamptz;
begin
  if auth.uid() is null then
    raise exception 'Authentication required';
  end if;

  if p_selected_answers is null or jsonb_typeof(p_selected_answers) <> 'array' then
    raise exception 'Selected answers must be a JSON array';
  end if;

  select * into exam
  from public.exam_sessions
  where id = p_session_id and user_id = auth.uid()
  for update;

  if not found then
    raise exception 'Exam session not found';
  end if;

  if exam.status <> 'in_progress' then
    raise exception 'This examination is no longer active';
  end if;

  deadline := exam.started_at + exam.duration_seconds * interval '1 second';
  if now() >= deadline then
    update public.exam_sessions
    set status = 'expired', submitted_at = deadline
    where id = exam.id;
    return jsonb_build_object('status', 'expired', 'deadline', deadline);
  end if;

  if not (p_question_id = any(exam.question_ids)) then
    raise exception 'Question does not belong to this examination';
  end if;

  if not exists (
    select 1 from public.questions q
    where q.id = p_question_id and q.verification_status = 'published'
  ) then
    raise exception 'Question is not available';
  end if;

  insert into public.exam_answers (
    session_id, question_id, selected_answers, flagged, answered_at
  ) values (
    exam.id, p_question_id, p_selected_answers, coalesce(p_flagged, false), now()
  )
  on conflict (session_id, question_id) do update
  set selected_answers = excluded.selected_answers,
      flagged = excluded.flagged,
      answered_at = excluded.answered_at;

  return jsonb_build_object('status', 'saved');
end;
$$;

revoke all on function public.save_exam_answer(uuid, uuid, jsonb, boolean) from public, anon;
grant execute on function public.save_exam_answer(uuid, uuid, jsonb, boolean) to authenticated;

-- Submission is server-authoritative. An expired session is closed as expired;
-- the client cannot extend its deadline by changing a local clock or timer.
create or replace function public.submit_exam_session(p_session_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  exam public.exam_sessions%rowtype;
  calculated_score numeric(10,2);
  calculated_total numeric(10,2);
  calculated_correct integer;
  final_status text;
  deadline timestamptz;
begin
  if auth.uid() is null then
    raise exception 'Authentication required';
  end if;

  select * into exam
  from public.exam_sessions
  where id = p_session_id and user_id = auth.uid()
  for update;

  if not found then
    raise exception 'Exam session not found';
  end if;

  if exam.status <> 'in_progress' then
    return jsonb_build_object(
      'status', exam.status,
      'score', exam.score,
      'total_marks', exam.total_marks,
      'submitted_at', exam.submitted_at
    );
  end if;

  deadline := exam.started_at + exam.duration_seconds * interval '1 second';
  final_status := case when now() >= deadline then 'expired' else 'submitted' end;

  select
    coalesce(sum(case when a.selected_answers = k.correct_answers then q.marks else 0 end), 0),
    coalesce(sum(q.marks), 0),
    count(*) filter (where a.selected_answers = k.correct_answers)
  into calculated_score, calculated_total, calculated_correct
  from unnest(exam.question_ids) as requested(question_id)
  join public.questions q on q.id = requested.question_id
  join public.question_keys k on k.question_id = q.id
  left join public.exam_answers a
    on a.session_id = exam.id and a.question_id = q.id;

  update public.exam_sessions
  set status = final_status,
      submitted_at = case when final_status = 'expired' then deadline else now() end,
      score = calculated_score,
      total_marks = calculated_total
  where id = exam.id;

  return jsonb_build_object(
    'status', final_status,
    'score', calculated_score,
    'total_marks', calculated_total,
    'correct_count', calculated_correct,
    'submitted_at', case when final_status = 'expired' then deadline else now() end
  );
end;
$$;

revoke all on function public.submit_exam_session(uuid) from public, anon;
grant execute on function public.submit_exam_session(uuid) to authenticated;

-- Keep the practice answer RPC unavailable to anonymous clients as well.
revoke all on function public.reveal_practice_answer(uuid) from public, anon;
grant execute on function public.reveal_practice_answer(uuid) to authenticated;

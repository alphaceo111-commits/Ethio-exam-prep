-- Do not start an exam unless every selected published question has a
-- verified answer key; otherwise scoring could silently omit questions.
create or replace function public.start_exam_session(
  p_mode text,
  p_question_ids uuid[],
  p_duration_seconds integer
)
returns public.exam_sessions
language plpgsql
security definer
set search_path = public
as $$
declare
  created_session public.exam_sessions%rowtype;
  scorable_questions integer;
begin
  if auth.uid() is null then
    raise exception 'Authentication required';
  end if;

  if p_mode not in ('mock', 'subject', 'chapter', 'practice', 'past_paper') then
    raise exception 'Unsupported examination mode';
  end if;

  if p_question_ids is null
     or cardinality(p_question_ids) < 1
     or cardinality(p_question_ids) > 200 then
    raise exception 'An examination must contain between 1 and 200 questions';
  end if;

  if (select count(distinct question_id) from unnest(p_question_ids) as ids(question_id))
     <> cardinality(p_question_ids) then
    raise exception 'Duplicate question IDs are not allowed';
  end if;

  if p_duration_seconds is null or p_duration_seconds < 1 or p_duration_seconds > 14400 then
    raise exception 'Examination duration must be between 1 second and 4 hours';
  end if;

  select count(*) into scorable_questions
  from public.questions q
  join public.question_keys k on k.question_id = q.id
  where q.id = any(p_question_ids)
    and q.verification_status = 'published';

  if scorable_questions <> cardinality(p_question_ids) then
    raise exception 'Every exam question must be published and have a verified answer key';
  end if;

  if exists (
    select 1 from public.exam_sessions s
    where s.user_id = auth.uid() and s.status = 'in_progress'
      and now() < s.started_at + s.duration_seconds * interval '1 second'
  ) then
    raise exception 'Finish or allow your current examination to expire first';
  end if;

  insert into public.exam_sessions (user_id, mode, question_ids, duration_seconds)
  values (auth.uid(), p_mode, p_question_ids, p_duration_seconds)
  returning * into created_session;

  return created_session;
end;
$$;

revoke all on function public.start_exam_session(text, uuid[], integer) from public, anon;
grant execute on function public.start_exam_session(text, uuid[], integer) to authenticated;

-- A session whose server deadline has passed is no longer considered active
-- when deciding whether a practice answer may be revealed.
create or replace function public.reveal_practice_answer(p_question_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  result jsonb;
begin
  if auth.uid() is null then
    raise exception 'Authentication required';
  end if;

  if exists (
    select 1 from public.exam_sessions s
    where s.user_id = auth.uid()
      and s.status = 'in_progress'
      and now() < s.started_at + s.duration_seconds * interval '1 second'
      and p_question_id = any(s.question_ids)
  ) then
    raise exception 'Answer key is hidden while this question is in an active examination';
  end if;

  select jsonb_build_object(
    'correct_answers', k.correct_answers,
    'explanation', k.explanation
  )
  into result
  from public.questions q
  join public.question_keys k on k.question_id = q.id
  where q.id = p_question_id and q.verification_status = 'published';

  if result is null then
    raise exception 'Verified answer is unavailable';
  end if;
  return result;
end;
$$;

revoke all on function public.reveal_practice_answer(uuid) from public, anon;
grant execute on function public.reveal_practice_answer(uuid) to authenticated;

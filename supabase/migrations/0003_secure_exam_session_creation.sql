-- Prevent clients from choosing arbitrary session durations or unpublished
-- questions. All authenticated exam sessions must be created server-side.

revoke insert on public.exam_sessions from anon, authenticated;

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
  available_questions integer;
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

  select count(*) into available_questions
  from public.questions q
  where q.id = any(p_question_ids)
    and q.verification_status = 'published';

  if available_questions <> cardinality(p_question_ids) then
    raise exception 'One or more questions are not published or do not exist';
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

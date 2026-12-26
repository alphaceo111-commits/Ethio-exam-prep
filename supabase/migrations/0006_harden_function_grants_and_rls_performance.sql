-- Harden trigger/helper RPC exposure and avoid per-row auth.uid() evaluation.
-- Trigger functions are invoked by PostgreSQL triggers, not by application clients.
revoke all on function public.handle_new_student_profile() from public, anon, authenticated;

-- This helper is used by authenticated RLS policies. It must not be callable
-- by anonymous clients through the exposed Data API.
revoke all on function public.is_platform_admin() from public, anon;
grant execute on function public.is_platform_admin() to authenticated;

-- Cache auth.uid() once per statement in row-level policies.
alter policy profiles_read_own_or_admin on public.profiles
  using (id = (select auth.uid()) or public.is_platform_admin());
alter policy profiles_update_own_or_admin on public.profiles
  using (id = (select auth.uid()) or public.is_platform_admin())
  with check (id = (select auth.uid()) or public.is_platform_admin());
alter policy profiles_insert_self on public.profiles
  with check (id = (select auth.uid()));

alter policy sessions_owner_read on public.exam_sessions
  using (user_id = (select auth.uid()) or public.is_platform_admin());
alter policy sessions_owner_insert on public.exam_sessions
  with check (user_id = (select auth.uid()));

alter policy exam_answers_owner_read on public.exam_answers
  using (
    exists (
      select 1 from public.exam_sessions s
      where s.id = session_id
        and (s.user_id = (select auth.uid()) or public.is_platform_admin())
    )
  );

alter policy study_attempts_owner_access on public.study_attempts
  using (user_id = (select auth.uid()) or public.is_platform_admin())
  with check (user_id = (select auth.uid()) or public.is_platform_admin());
alter policy bookmarks_owner_access on public.bookmarks
  using (user_id = (select auth.uid()) or public.is_platform_admin())
  with check (user_id = (select auth.uid()) or public.is_platform_admin());
alter policy study_tasks_owner_access on public.study_tasks
  using (user_id = (select auth.uid()) or public.is_platform_admin())
  with check (user_id = (select auth.uid()) or public.is_platform_admin());

alter policy student_progress_events_read_own on public.student_progress_events
  using (user_id = (select auth.uid()));
alter policy student_progress_events_insert_own on public.student_progress_events
  with check (user_id = (select auth.uid()));

alter policy student_bookmarks_owner_access on public.student_bookmarks
  using (user_id = (select auth.uid()))
  with check (user_id = (select auth.uid()));

alter policy student_exam_attempts_read_own on public.student_exam_attempts
  using (user_id = (select auth.uid()));
alter policy student_exam_attempts_insert_own on public.student_exam_attempts
  with check (user_id = (select auth.uid()));

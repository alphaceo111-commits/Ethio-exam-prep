-- Reduce overlapping permissive SELECT policies while preserving admin write access.
-- The helper only reads the caller's JWT claims, so SECURITY INVOKER is sufficient.
create or replace function public.is_platform_admin()
returns boolean
language sql
stable
security invoker
set search_path = public
as $$
  select coalesce((auth.jwt() -> 'app_metadata' ->> 'role') = 'admin', false);
$$;

-- RLS policies call this for both anonymous published-content reads and
-- authenticated admin checks. It reads only JWT claims and exposes no table data.
revoke all on function public.is_platform_admin() from public;
grant execute on function public.is_platform_admin() to anon, authenticated;

-- The existing published-read policies already include the admin exception.
-- Split ALL into write-only policies so admins do not create a second SELECT policy.
drop policy if exists announcements_admin_manage on public.announcements;
create policy announcements_admin_insert on public.announcements
  for insert to authenticated with check (public.is_platform_admin());
create policy announcements_admin_update on public.announcements
  for update to authenticated using (public.is_platform_admin())
  with check (public.is_platform_admin());
create policy announcements_admin_delete on public.announcements
  for delete to authenticated using (public.is_platform_admin());

drop policy if exists chapters_admin_manage on public.chapters;
create policy chapters_admin_insert on public.chapters
  for insert to authenticated with check (public.is_platform_admin());
create policy chapters_admin_update on public.chapters
  for update to authenticated using (public.is_platform_admin())
  with check (public.is_platform_admin());
create policy chapters_admin_delete on public.chapters
  for delete to authenticated using (public.is_platform_admin());

drop policy if exists papers_admin_manage on public.papers;
create policy papers_admin_insert on public.papers
  for insert to authenticated with check (public.is_platform_admin());
create policy papers_admin_update on public.papers
  for update to authenticated using (public.is_platform_admin())
  with check (public.is_platform_admin());
create policy papers_admin_delete on public.papers
  for delete to authenticated using (public.is_platform_admin());

drop policy if exists questions_admin_manage on public.questions;
create policy questions_admin_insert on public.questions
  for insert to authenticated with check (public.is_platform_admin());
create policy questions_admin_update on public.questions
  for update to authenticated using (public.is_platform_admin())
  with check (public.is_platform_admin());
create policy questions_admin_delete on public.questions
  for delete to authenticated using (public.is_platform_admin());

drop policy if exists subjects_admin_manage on public.subjects;
create policy subjects_admin_insert on public.subjects
  for insert to authenticated with check (public.is_platform_admin());
create policy subjects_admin_update on public.subjects
  for update to authenticated using (public.is_platform_admin())
  with check (public.is_platform_admin());
create policy subjects_admin_delete on public.subjects
  for delete to authenticated using (public.is_platform_admin());

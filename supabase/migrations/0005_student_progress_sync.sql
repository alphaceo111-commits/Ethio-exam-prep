-- Cloud synchronization for offline-first student activity.
-- Every event has a client-generated UUID so retries are idempotent and
-- multiple devices can merge without overwriting each other's attempt counts.

create table if not exists public.student_progress_events (
  event_id uuid primary key,
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  question_id text not null,
  selected_answer integer not null check (selected_answer >= 0),
  is_correct boolean not null,
  occurred_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  check (user_id = auth.uid())
);

create index if not exists student_progress_events_user_time_idx
  on public.student_progress_events(user_id, occurred_at desc);

alter table public.student_progress_events enable row level security;

create policy "student_progress_events_read_own"
  on public.student_progress_events
  for select to authenticated
  using (user_id = auth.uid());

create policy "student_progress_events_insert_own"
  on public.student_progress_events
  for insert to authenticated
  with check (user_id = auth.uid());

revoke all on public.student_progress_events from anon;
grant select, insert on public.student_progress_events to authenticated;

-- A tombstone-style bookmark row lets an unbookmark operation synchronize too.
create table if not exists public.student_bookmarks (
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  question_id text not null,
  is_bookmarked boolean not null,
  updated_at timestamptz not null default now(),
  primary key (user_id, question_id),
  check (user_id = auth.uid())
);

alter table public.student_bookmarks enable row level security;

create policy "student_bookmarks_owner_access"
  on public.student_bookmarks
  for all to authenticated
  using (user_id = auth.uid())
  with check (user_id = auth.uid());

revoke all on public.student_bookmarks from anon;
grant select, insert, update, delete on public.student_bookmarks to authenticated;

create table if not exists public.student_exam_attempts (
  attempt_id uuid primary key,
  user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  mode text not null check (mode in ('practice', 'mock_exam', 'past_paper')),
  subject text not null,
  question_count integer not null check (question_count > 0),
  correct_count integer not null check (correct_count between 0 and question_count),
  completed_at timestamptz not null,
  created_at timestamptz not null default now(),
  check (user_id = auth.uid())
);

create index if not exists student_exam_attempts_user_time_idx
  on public.student_exam_attempts(user_id, completed_at desc);

alter table public.student_exam_attempts enable row level security;

create policy "student_exam_attempts_read_own"
  on public.student_exam_attempts
  for select to authenticated
  using (user_id = auth.uid());

create policy "student_exam_attempts_insert_own"
  on public.student_exam_attempts
  for insert to authenticated
  with check (user_id = auth.uid());

revoke all on public.student_exam_attempts from anon;
grant select, insert on public.student_exam_attempts to authenticated;

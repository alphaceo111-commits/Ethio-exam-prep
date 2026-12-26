-- ETHIO EXAM PREP initial Supabase schema.
-- Admin privileges are read from auth app_metadata (never user-editable user_metadata).
create extension if not exists pgcrypto;

create or replace function public.is_platform_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$$
  select coalesce((auth.jwt() -> 'app_metadata' ->> 'role') = 'admin', false);
$$;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text not null default '',
  grade smallint not null default 12 check (grade between 9 and 12),
  stream text not null default 'natural' check (stream in ('natural','social')),
  preferred_language text not null default 'en' check (preferred_language in ('en','am')),
  public_profile boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);


-- Create a student profile at signup; privilege/role fields are never read
-- from user-editable signup metadata.
create or replace function public.handle_new_student_profile()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.profiles (id, display_name, preferred_language)
  values (
    new.id,
    coalesce(new.raw_user_meta_data ->> 'display_name', ''),
    case when new.raw_user_meta_data ->> 'preferred_language' = 'am' then 'am' else 'en' end
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created_profile on auth.users;
create trigger on_auth_user_created_profile
after insert on auth.users
for each row execute procedure public.handle_new_student_profile();

create table if not exists public.subjects (
  id text primary key,
  stream text not null check (stream in ('natural','social','both')),
  name_en text not null,
  name_am text,
  grade smallint not null default 12 check (grade between 9 and 12),
  is_published boolean not null default false
);

create table if not exists public.chapters (
  id uuid primary key default gen_random_uuid(),
  subject_id text not null references public.subjects(id) on delete cascade,
  title_en text not null,
  title_am text,
  description text,
  order_index integer not null default 0,
  is_published boolean not null default false,
  unique(subject_id, order_index)
);

create table if not exists public.papers (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  exam_year smallint not null,
  calendar_system text not null check (calendar_system in ('ethiopian','gregorian','unknown')),
  exam_type text not null default 'university_entrance',
  grade smallint not null default 12 check (grade between 9 and 12),
  stream text not null check (stream in ('natural','social','both')),
  subject_id text not null references public.subjects(id),
  session_label text,
  source_title text,
  source_url text,
  storage_path text,
  original_filename text,
  sha256 text,
  duration_minutes integer check (duration_minutes is null or duration_minutes > 0),
  total_marks numeric(8,2) check (total_marks is null or total_marks >= 0),
  verification_status text not null default 'draft'
    check (verification_status in ('draft','under_review','verified','published','rejected')),
  verified_by uuid references auth.users(id),
  verified_at timestamptz,
  created_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  check (verification_status <> 'published' or (storage_path is not null and verified_by is not null and verified_at is not null))
);

create table if not exists public.questions (
  id uuid primary key default gen_random_uuid(),
  subject_id text not null references public.subjects(id),
  chapter_id uuid references public.chapters(id) on delete set null,
  paper_id uuid references public.papers(id) on delete set null,
  topic text,
  question_type text not null default 'single_choice'
    check (question_type in ('single_choice','multiple_choice','image','diagram','table','graph','passage','short_answer')),
  prompt jsonb not null,
  options jsonb not null default '[]'::jsonb,
  explanation jsonb,
  difficulty text not null default 'medium' check (difficulty in ('easy','medium','hard')),
  marks numeric(8,2) not null default 1 check (marks >= 0),
  source_type text not null check (source_type in ('official_past_paper','original_editorial')),
  source_reference text,
  source_year smallint,
  calendar_system text check (calendar_system in ('ethiopian','gregorian','unknown')),
  verification_status text not null default 'draft'
    check (verification_status in ('draft','under_review','verified','published','rejected')),
  verified_by uuid references auth.users(id),
  verified_at timestamptz,
  created_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  check (
    source_type <> 'official_past_paper'
    or (paper_id is not null and source_reference is not null and source_year is not null)
  ),
  check (
    verification_status <> 'published'
    or (verified_by is not null and verified_at is not null)
  )
);


-- Answer keys are kept separate so a student cannot fetch correct answers
-- from the published question-bank endpoint during an active examination.
create table if not exists public.question_keys (
  question_id uuid primary key references public.questions(id) on delete cascade,
  correct_answers jsonb not null,
  explanation jsonb,
  verified_by uuid references auth.users(id),
  verified_at timestamptz not null default now()
);

create table if not exists public.exam_sessions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  mode text not null check (mode in ('mock','subject','chapter','practice','past_paper')),
  status text not null default 'in_progress' check (status in ('in_progress','submitted','expired','abandoned')),
  question_ids uuid[] not null,
  started_at timestamptz not null default now(),
  submitted_at timestamptz,
  duration_seconds integer not null check (duration_seconds > 0),
  score numeric(10,2),
  total_marks numeric(10,2),
  submission_key uuid not null default gen_random_uuid(),
  created_at timestamptz not null default now(),
  unique(user_id, submission_key)
);

create table if not exists public.exam_answers (
  id uuid primary key default gen_random_uuid(),
  session_id uuid not null references public.exam_sessions(id) on delete cascade,
  question_id uuid not null references public.questions(id),
  selected_answers jsonb not null default '[]'::jsonb,
  flagged boolean not null default false,
  answered_at timestamptz,
  unique(session_id, question_id)
);

create table if not exists public.study_attempts (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  question_id uuid not null references public.questions(id),
  selected_answers jsonb not null default '[]'::jsonb,
  is_correct boolean not null,
  attempted_at timestamptz not null default now()
);

create table if not exists public.bookmarks (
  user_id uuid not null references auth.users(id) on delete cascade,
  question_id uuid not null references public.questions(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key(user_id, question_id)
);

create table if not exists public.study_tasks (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  title text not null,
  subject_id text references public.subjects(id),
  due_date date,
  completed_at timestamptz,
  created_at timestamptz not null default now()
);

create table if not exists public.announcements (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  body text not null,
  published_at timestamptz,
  created_by uuid references auth.users(id),
  created_at timestamptz not null default now()
);

create index if not exists questions_subject_chapter_idx on public.questions(subject_id, chapter_id);
create index if not exists questions_publication_idx on public.questions(verification_status, source_type);
create index if not exists papers_archive_idx on public.papers(exam_year, calendar_system, stream, subject_id);
create index if not exists exam_sessions_user_time_idx on public.exam_sessions(user_id, started_at desc);
create index if not exists study_attempts_user_time_idx on public.study_attempts(user_id, attempted_at desc);

alter table public.profiles enable row level security;
alter table public.subjects enable row level security;
alter table public.chapters enable row level security;
alter table public.papers enable row level security;
alter table public.questions enable row level security;
alter table public.question_keys enable row level security;
alter table public.exam_sessions enable row level security;
alter table public.exam_answers enable row level security;
alter table public.study_attempts enable row level security;
alter table public.bookmarks enable row level security;
alter table public.study_tasks enable row level security;
alter table public.announcements enable row level security;

create policy "profiles_read_own_or_admin" on public.profiles
for select to authenticated using (id = auth.uid() or public.is_platform_admin());
create policy "profiles_update_own_or_admin" on public.profiles
for update to authenticated using (id = auth.uid() or public.is_platform_admin())
with check (id = auth.uid() or public.is_platform_admin());
create policy "profiles_insert_self" on public.profiles
for insert to authenticated with check (id = auth.uid());

create policy "subjects_read_published" on public.subjects
for select to anon, authenticated using (is_published or public.is_platform_admin());
create policy "subjects_admin_manage" on public.subjects
for all to authenticated using (public.is_platform_admin()) with check (public.is_platform_admin());

create policy "chapters_read_published" on public.chapters
for select to anon, authenticated using (is_published or public.is_platform_admin());
create policy "chapters_admin_manage" on public.chapters
for all to authenticated using (public.is_platform_admin()) with check (public.is_platform_admin());

create policy "papers_read_published" on public.papers
for select to anon, authenticated using (verification_status = 'published' or public.is_platform_admin());
create policy "papers_admin_manage" on public.papers
for all to authenticated using (public.is_platform_admin()) with check (public.is_platform_admin());

create policy "questions_read_published" on public.questions
for select to anon, authenticated using (verification_status = 'published' or public.is_platform_admin());
create policy "questions_admin_manage" on public.questions
for all to authenticated using (public.is_platform_admin()) with check (public.is_platform_admin());
create policy "question_keys_admin_only" on public.question_keys
for all to authenticated using (public.is_platform_admin()) with check (public.is_platform_admin());

create policy "sessions_owner_read" on public.exam_sessions
for select to authenticated using (user_id = auth.uid() or public.is_platform_admin());
create policy "sessions_owner_insert" on public.exam_sessions
for insert to authenticated with check (user_id = auth.uid());
-- Students may read their own sessions but cannot edit score/status fields.
create policy "exam_answers_owner_read" on public.exam_answers
for select to authenticated using (
  exists (select 1 from public.exam_sessions s where s.id = session_id and (s.user_id = auth.uid() or public.is_platform_admin()))
);
create policy "exam_answers_insert_while_active" on public.exam_answers
for insert to authenticated with check (
  exists (select 1 from public.exam_sessions s where s.id = session_id and s.user_id = auth.uid() and s.status = 'in_progress')
);
create policy "exam_answers_update_while_active" on public.exam_answers
for update to authenticated using (
  exists (select 1 from public.exam_sessions s where s.id = session_id and s.user_id = auth.uid() and s.status = 'in_progress')
) with check (
  exists (select 1 from public.exam_sessions s where s.id = session_id and s.user_id = auth.uid() and s.status = 'in_progress')
);
revoke update on public.exam_sessions from anon, authenticated;
revoke delete on public.exam_sessions from anon, authenticated;
revoke delete on public.exam_answers from anon, authenticated;

create policy "study_attempts_owner_access" on public.study_attempts
for all to authenticated using (user_id = auth.uid() or public.is_platform_admin())
with check (user_id = auth.uid() or public.is_platform_admin());

create policy "bookmarks_owner_access" on public.bookmarks
for all to authenticated using (user_id = auth.uid() or public.is_platform_admin())
with check (user_id = auth.uid() or public.is_platform_admin());

create policy "study_tasks_owner_access" on public.study_tasks
for all to authenticated using (user_id = auth.uid() or public.is_platform_admin())
with check (user_id = auth.uid() or public.is_platform_admin());

create policy "announcements_read_published" on public.announcements
for select to anon, authenticated using (published_at is not null or public.is_platform_admin());
create policy "announcements_admin_manage" on public.announcements
for all to authenticated using (public.is_platform_admin()) with check (public.is_platform_admin());


-- Practice explanations are delivered through an authenticated RPC.
-- During mock exams, do not call this until the session has been submitted.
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
    where s.user_id = auth.uid() and s.status = 'in_progress'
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

-- Server-authoritative, idempotent exam submission. Correct answers never
-- need to be sent to the Android client before the session is submitted.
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
begin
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
  set status = 'submitted',
      submitted_at = now(),
      score = calculated_score,
      total_marks = calculated_total
  where id = exam.id;

  return jsonb_build_object(
    'status', 'submitted',
    'score', calculated_score,
    'total_marks', calculated_total,
    'correct_count', calculated_correct,
    'submitted_at', now()
  );
end;
$$;

-- NOTE: Never place the Supabase service-role key in the Android app.
-- Create the first admin by assigning app_metadata.role = 'admin' through a trusted server/admin process.

-- Student registration profile fields. User metadata is used only for profile display data,
-- never for authorization or access-control decisions.
alter table public.profiles
  add column if not exists username text;

create unique index if not exists profiles_username_lower_unique
  on public.profiles (lower(username))
  where username is not null;

alter table public.profiles
  add constraint profiles_username_format
  check (username is null or username ~ '^[a-z0-9_]{3,20}$');

create or replace function public.handle_new_student_profile()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  requested_grade integer;
  requested_stream text;
  requested_username text;
begin
  requested_grade := case
    when coalesce(new.raw_user_meta_data ->> 'grade', '') ~ '^(9|10|11|12)$'
      then (new.raw_user_meta_data ->> 'grade')::integer
    else 12
  end;
  requested_stream := case
    when new.raw_user_meta_data ->> 'stream' in ('natural','social')
      then new.raw_user_meta_data ->> 'stream'
    else 'natural'
  end;
  requested_username := lower(coalesce(new.raw_user_meta_data ->> 'username', ''));

  insert into public.profiles (id, display_name, username, grade, stream, preferred_language)
  values (
    new.id,
    left(coalesce(new.raw_user_meta_data ->> 'display_name', ''), 100),
    case when requested_username ~ '^[a-z0-9_]{3,20}$' then requested_username else null end,
    requested_grade,
    requested_stream,
    case when new.raw_user_meta_data ->> 'preferred_language' = 'am' then 'am' else 'en' end
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

revoke all on function public.handle_new_student_profile() from public, anon, authenticated;

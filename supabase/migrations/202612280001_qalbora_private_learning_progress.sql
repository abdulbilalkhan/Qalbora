-- QALBORA private learning-progress schema.
-- Apply this migration to the dedicated Supabase project before enabling cloud sync.
-- Every row is scoped to auth.uid(); never disable RLS on these tables.

create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    display_name text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.quran_reading_progress (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    surah_number smallint not null check (surah_number between 1 and 114),
    last_ayah_number smallint not null default 0 check (last_ayah_number >= 0),
    completed_ayahs integer[] not null default '{}',
    updated_at timestamptz not null default now(),
    unique (user_id, surah_number)
);

create table if not exists public.qaida_lesson_progress (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    lesson_id text not null check (length(trim(lesson_id)) between 1 and 120),
    last_position integer not null default 0 check (last_position >= 0),
    is_completed boolean not null default false,
    completed_at timestamptz,
    updated_at timestamptz not null default now(),
    unique (user_id, lesson_id),
    check ((is_completed and completed_at is not null) or (not is_completed))
);

create index if not exists quran_progress_user_updated_idx
    on public.quran_reading_progress (user_id, updated_at desc);
create index if not exists qaida_progress_user_updated_idx
    on public.qaida_lesson_progress (user_id, updated_at desc);

alter table public.profiles enable row level security;
alter table public.quran_reading_progress enable row level security;
alter table public.qaida_lesson_progress enable row level security;

drop policy if exists "profiles_select_own" on public.profiles;
create policy "profiles_select_own" on public.profiles
    for select to authenticated using ((select auth.uid()) = id);
drop policy if exists "profiles_insert_own" on public.profiles;
create policy "profiles_insert_own" on public.profiles
    for insert to authenticated with check ((select auth.uid()) = id);
drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own" on public.profiles
    for update to authenticated
    using ((select auth.uid()) = id)
    with check ((select auth.uid()) = id);

drop policy if exists "quran_progress_select_own" on public.quran_reading_progress;
create policy "quran_progress_select_own" on public.quran_reading_progress
    for select to authenticated using ((select auth.uid()) = user_id);
drop policy if exists "quran_progress_insert_own" on public.quran_reading_progress;
create policy "quran_progress_insert_own" on public.quran_reading_progress
    for insert to authenticated with check ((select auth.uid()) = user_id);
drop policy if exists "quran_progress_update_own" on public.quran_reading_progress;
create policy "quran_progress_update_own" on public.quran_reading_progress
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);
drop policy if exists "quran_progress_delete_own" on public.quran_reading_progress;
create policy "quran_progress_delete_own" on public.quran_reading_progress
    for delete to authenticated using ((select auth.uid()) = user_id);

drop policy if exists "qaida_progress_select_own" on public.qaida_lesson_progress;
create policy "qaida_progress_select_own" on public.qaida_lesson_progress
    for select to authenticated using ((select auth.uid()) = user_id);
drop policy if exists "qaida_progress_insert_own" on public.qaida_lesson_progress;
create policy "qaida_progress_insert_own" on public.qaida_lesson_progress
    for insert to authenticated with check ((select auth.uid()) = user_id);
drop policy if exists "qaida_progress_update_own" on public.qaida_lesson_progress;
create policy "qaida_progress_update_own" on public.qaida_lesson_progress
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);
drop policy if exists "qaida_progress_delete_own" on public.qaida_lesson_progress;
create policy "qaida_progress_delete_own" on public.qaida_lesson_progress
    for delete to authenticated using ((select auth.uid()) = user_id);

-- Deliberately do not grant anon access or expose service-role credentials to clients.

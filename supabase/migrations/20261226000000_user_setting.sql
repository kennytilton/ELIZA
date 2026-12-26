-- One row per setting per user. Row level security limits each signed-in user,
-- anonymous users included, to their own rows.
create table if not exists public.user_setting (
  owner_id uuid not null default auth.uid() references auth.users (id),
  setting_key text not null,
  setting_value jsonb,
  updated_at timestamptz not null default now(),
  primary key (owner_id, setting_key)
);

alter table public.user_setting enable row level security;

create policy "Users read their own settings"
  on public.user_setting for select to authenticated
  using (owner_id = (select auth.uid()));

create policy "Users insert their own settings"
  on public.user_setting for insert to authenticated
  with check (owner_id = (select auth.uid()));

create policy "Users update their own settings"
  on public.user_setting for update to authenticated
  using (owner_id = (select auth.uid()))
  with check (owner_id = (select auth.uid()));

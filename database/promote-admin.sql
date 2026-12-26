USE krikbuzz;
-- Replace the email with the account created through /api/auth/signup.
UPDATE app_users SET role = 'ADMIN' WHERE email = 'your-email@example.com';

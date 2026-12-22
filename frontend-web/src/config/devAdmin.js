/**
 * Development shortcut: the staff dashboard signs in as a fictitious admin so it can be tested
 * before the real admin sign-in exists. The account is created by the backend when DEV_ADMIN=true.
 * Production builds switch this off (see webpack.config.js); delete this file with the shortcut
 * once the team's real authentication is in place.
 */
export const DEV_ADMIN = {
  enabled: process.env.DEV_ADMIN_AUTO_LOGIN !== 'false',
  email: process.env.DEV_ADMIN_EMAIL,
  password: process.env.DEV_ADMIN_PASSWORD,
};

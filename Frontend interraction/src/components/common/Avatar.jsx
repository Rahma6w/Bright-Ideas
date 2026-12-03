export default function Avatar({ user, size = 32 }) {
  // Decorative: the person's name is always written next to it.
  return <img className="avatar" src={user.avatar} alt="" width={size} height={size} />;
}

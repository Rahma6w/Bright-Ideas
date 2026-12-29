// Bright Ideas — Composant React (MuralArt) du domaine common.
// Decorative blob, squiggle and sparkles (colours come from CSS variables in mural.css).
export default function MuralArt() {
  return (
    <svg className="mural-art" viewBox="0 0 350 245" fill="none" aria-hidden="true" focusable="false">
      <path d="M188 131c28-48 73-64 112-44 46 23 74 17 83 45 13 39-53 101-120 105-56 4-108-50-75-106Z" fill="var(--art-pink)" opacity=".23" />
      <path d="M112 173c-29-36-5-60 33-71 55-16 48-79 104-72 61 9 88 48 70 90-17 39-64 44-109 58-42 14-72 27-98-5Z" fill="var(--art-lavender)" />
      <path d="M169 200c59-9 122-70 173-79 18-3 26 11 11 21-39 25-137 96-190 83-29-7-16-21 6-25Z" fill="var(--art-gold)" opacity=".76" />
      <path d="M155 171c38-32 89-41 112-76 41-63-72-52-65 3 5 42 89 46 127-6" stroke="var(--art-line)" strokeWidth="4" strokeLinecap="round" opacity=".7" />
      <path d="M253 39c11 0 15-5 17-17 2 12 6 17 17 17-11 2-15 7-17 18-2-11-6-16-17-18Z" fill="var(--art-gold)" />
      <path d="M113 130c11 0 15-5 17-17 2 12 6 17 17 17-11 2-15 7-17 18-2-11-6-16-17-18Z" fill="var(--art-line)" />
      <path d="m306 163 3-21 4 20 20 3-20 4-3 20-4-20-20-4 20-2Z" fill="var(--art-spark)" />
      <circle cx="309" cy="61" r="6" fill="var(--art-pink)" />
      <circle cx="162" cy="58" r="5" fill="var(--art-line)" opacity=".35" />
      <circle cx="209" cy="211" r="4" fill="var(--art-pink)" />
      <circle cx="190" cy="37" r="3" fill="var(--art-pink)" />
    </svg>
  );
}

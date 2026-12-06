export default function Presentation() {
  return (
    <section className="presentation">
      <p className="presentation__eyebrow">A home for the not-yet</p>
      <h1 className="presentation__title">Good ideas get better when they’re shared</h1>
      <p className="presentation__subtitle">
        <span>A small spark. A different perspective. </span>
        <span>A community that helps you take the next step.</span>
      </p>

      <div className="presentation__testimonial">
        <p className="presentation__quote">
          “I came with a sketch. I left with three collaborators and a reason to keep going.”
        </p>
        <div className="presentation__author">
          <img src="/assets/images/alex-morgan.png" alt="" width="40" height="40" />
          <div>
            <p>Alex Morgan</p>
            <p>Designer &amp; community builder</p>
          </div>
        </div>
      </div>

      <p className="presentation__footer">Share freely. Build together. Stay curious.</p>
    </section>
  );
}

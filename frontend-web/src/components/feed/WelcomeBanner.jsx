import ShareIdeaButton from '../common/ShareIdeaButton';

export default function WelcomeBanner() {
  return (
    <section className="welcome" aria-labelledby="welcome-title">
      <p className="welcome__kicker">The future is a group project</p>
      <h1 className="welcome__title" id="welcome-title">
        What should exist next?
      </h1>
      <p className="welcome__text">Big possibilities start with small conversations.</p>
      <ShareIdeaButton className="welcome__button" />
    </section>
  );
}

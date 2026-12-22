import photo from '../../assets/alex-morgan.png'
import styles from './Presentation.module.css'

function Presentation() {
  return (
    <section className={styles.presentation}>
      <p className={styles.eyebrow}>A home for the not-yet</p>
      <h1 className={styles.title}>Good ideas get better when they’re shared</h1>
      <p className={styles.subtitle}>
        <span>A small spark. A different perspective. </span>
        <span>A community that helps you take the next step.</span>
      </p>

      <div className={styles.testimonial}>
        <p className={styles.quote}>
          “I came with a sketch. I left with three collaborators and a reason to keep going.”
        </p>
        <div className={styles.author}>
          <img src={photo} alt="Alex Morgan" />
          <div>
            <p>Alex Morgan</p>
            <p>Designer &amp; community builder</p>
          </div>
        </div>
      </div>

      <p className={styles.footer}>Share freely. Build together. Stay curious.</p>
    </section>
  )
}

export default Presentation

import form from '../Form.module.css'
import styles from '../Home/Home.module.css'

function Legal({ title, onBack }) {
  return (
    <main className={styles.home}>
      <h1>{title}</h1>
      <p>This text has not been published yet.</p>
      <button type="button" className={form.link} onClick={onBack}>Back</button>
    </main>
  )
}

export default Legal

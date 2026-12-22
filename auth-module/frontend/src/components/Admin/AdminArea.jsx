import { useState } from 'react'
import AdminShell from './AdminShell.jsx'
import AdminHome from './AdminHome.jsx'
import AdminUsers from './AdminUsers.jsx'
import AdminPublications from './AdminPublications.jsx'

// Zone d'administration (accessible aux comptes ADMIN) : accueil, comptes, publications.
function AdminArea({ admin, onExit, onSignedOut }) {
  const [section, setSection] = useState('home')

  return (
    <AdminShell admin={admin} section={section} onSection={setSection} onExit={onExit} onSignedOut={onSignedOut}>
      {section === 'home' && <AdminHome onSection={setSection} />}
      {section === 'users' && <AdminUsers onSignedOut={onSignedOut} />}
      {section === 'publications' && <AdminPublications onSignedOut={onSignedOut} />}
    </AdminShell>
  )
}

export default AdminArea

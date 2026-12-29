// Bright Ideas — Composant React (PostMenu) du domaine post.
import { useTranslation } from 'react-i18next';
import { useRef, useState } from 'react';
import { Flag, MoreVertical } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import ReportDialog from './ReportDialog';

// Fonction / Composant PostMenu.
export default function PostMenu({ post }) {
  const { t } = useTranslation();
  const { currentUser, requireSignIn } = useApp();
  const [isReporting, setIsReporting] = useState(false);
  const menuRef = useRef(null);

  if (currentUser?.userId === post.userId) return null;

  // Gestionnaire reportPost.
  const reportPost = () => {
    if (!requireSignIn('report an idea')) return;
    if (menuRef.current) menuRef.current.open = false;
    setIsReporting(true);
  };

  return (
    <>
      <details className="post-menu" ref={menuRef}>
        <summary className="post-menu__trigger" aria-label={t('More idea actions')}>
          <MoreVertical size={18} aria-hidden="true" />
        </summary>
        <div className="post-menu__items">
          <button type="button" onClick={reportPost}>
            <Flag size={14} aria-hidden="true" />
            {t('Report idea')}
          </button>
        </div>
      </details>
      {isReporting && (
        <ReportDialog
          targetType="POST"
          targetId={post.postId}
          targetLabel={post.title}
          onClose={() => setIsReporting(false)}
        />
      )}
    </>
  );
}

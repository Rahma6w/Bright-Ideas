import { useCallback, useEffect, useState } from 'react';
import { ArrowUpRight, Paperclip, X } from 'lucide-react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import Field from '../components/common/Field';
import LoadingSpinner from '../components/common/LoadingSpinner';
import PostCard from '../components/feed/PostCard';
import { CATEGORIES, categoryLabel } from '../config/categories';
import { SHARE_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { useSubmit } from '../hooks/useSubmit';
import { FILE_PATTERN, MAX_FILE_SIZE } from '../utils/validation';

const BLANK = {
  title: '',
  description: '',
  category: '',
  visibility: 'PUBLIC',
  status: 'DRAFT',
  mediaUrls: [],
  communityReactionEnabled: true,
};

const toForm = (post) => Object.fromEntries(Object.keys(BLANK).map((key) => [key, post[key]]));

function PostEditor({ postId }) {
  const { navigate, showToast, changePost } = useApp();
  const [form, setForm] = useState(BLANK);
  const [files, setFiles] = useState([]);
  const [savedPost, setSavedPost] = useState(null);
  const [myPosts, setMyPosts] = useState([]);
  const [isLoading, setIsLoading] = useState(Boolean(postId));
  const [loadError, setLoadError] = useState('');
  const [fileError, setFileError] = useState('');
  const { errors, serverError, isSending, submit } = useSubmit();
  const change = (key) => (value) => setForm((previous) => ({ ...previous, [key]: value }));

  const loadMine = useCallback(() => api.getMyPosts().then(setMyPosts, () => {}), []);

  useEffect(() => {
    loadMine();
    if (!postId) return;
    api.getPost(postId).then(
      (post) => {
        setSavedPost(post);
        setForm(toForm(post));
        setIsLoading(false);
      },
      (error) => {
        setLoadError(error.message);
        setIsLoading(false);
      },
    );
  }, [postId, loadMine]);

  const addFiles = (event) => {
    const selected = [...event.target.files];
    const allowed = selected.filter((file) => file.size <= MAX_FILE_SIZE && FILE_PATTERN.test(file.name));
    const room = 10 - form.mediaUrls.length - files.length;
    setFileError(
      allowed.length !== selected.length || allowed.length > room
        ? 'Some files were skipped. Use up to 10 images, PDF, DOC/DOCX or PPT/PPTX files of 20 MB or less.'
        : '',
    );
    setFiles([...files, ...allowed.slice(0, Math.max(0, room))]);
    event.target.value = '';
  };

  const save = (status) =>
    submit(
      {
        title: form.title.trim() ? '' : 'Give your idea a title first.',
        description: form.description.trim() ? '' : 'Add a description so people understand your idea.',
        category: form.category ? '' : 'Choose a category.',
      },
      async () => {
        const uploaded = [];
        // One at a time, remembering each success so a retry does not upload it twice.
        for (const file of files) {
          const { url } = await api.upload(file);
          uploaded.push(url);
          setFiles((list) => list.filter((item) => item !== file));
          setForm((previous) => ({ ...previous, mediaUrls: [...previous.mediaUrls, url] }));
        }
        const payload = { ...form, status, mediaUrls: [...form.mediaUrls, ...uploaded] };
        const result = savedPost
          ? await api.updatePost(savedPost.postId, payload)
          : await api.createPost(payload);
        setSavedPost(result);
        setForm(toForm(result));
        changePost(result.postId, result);
        showToast(status === 'DRAFT' ? 'Your draft has been saved' : 'Your idea is now published');
        loadMine();
      },
    );

  const remove = async () => {
    if (!window.confirm('Delete this idea? This cannot be undone.')) return;
    try {
      await api.deletePost(savedPost.postId);
      showToast('Your idea was deleted');
      setSavedPost(null);
      setForm(BLANK);
      setFiles([]);
      loadMine();
      navigate(SHARE_ROUTE);
    } catch (error) {
      showToast(error.message);
    }
  };

  const startNew = () => {
    setSavedPost(null);
    setForm(BLANK);
    setFiles([]);
    navigate(SHARE_ROUTE);
  };

  const open = (post) => {
    setSavedPost(post);
    setForm(toForm(post));
    setFiles([]);
    navigate(`${SHARE_ROUTE}/${post.postId}`);
  };

  if (isLoading) return <LoadingSpinner label="Opening your idea…" />;
  if (loadError) return <p className="alert alert--error" role="alert">{loadError}</p>;

  return (
    <>
      <form className="card form" onSubmit={(event) => event.preventDefault()} noValidate>
        {serverError && <p className="alert alert--error" role="alert">{serverError}</p>}
        <Field label={`Title · ${form.title.length} / 120`} maxLength={120} value={form.title} onChange={change('title')} placeholder="Give your idea a clear, memorable name" error={errors.title} />
        <Field label="Description" as="textarea" rows={7} maxLength={10000} value={form.description} onChange={change('description')} placeholder="What should exist, and why does it matter? Who could it help?" error={errors.description} />
        <div className="form__row">
          <Field label="Category" as="select" value={form.category} onChange={change('category')} error={errors.category}>
            <option value="">Select a category</option>
            {CATEGORIES.map(({ id, label }) => <option key={id} value={id}>{label}</option>)}
          </Field>
          <Field label="Visibility" as="select" value={form.visibility} onChange={change('visibility')}>
            <option value="PUBLIC">Public · Anyone can discover this</option>
            <option value="PRIVATE">Private · Only you can see this</option>
          </Field>
        </div>

        <label className="upload">
          <input type="file" multiple accept="image/png,image/jpeg,image/gif,image/webp,.pdf,.doc,.docx,.ppt,.pptx" onChange={addFiles} />
          <strong>Drop something that brings it to life</strong>
          <span>Images, PDF, DOCX or PPTX · up to 20 MB</span>
        </label>
        {fileError && <p className="field__error" role="alert">{fileError}</p>}
        {(form.mediaUrls.length > 0 || files.length > 0) && (
          <ul className="file-list">
            {form.mediaUrls.map((url, index) => (
              <li key={url}>
                <Paperclip size={13} aria-hidden="true" />
                <span>Attached file {index + 1} ({url.split('.').pop()})</span>
                <button type="button" aria-label={`Remove attached file ${index + 1}`} onClick={() => change('mediaUrls')(form.mediaUrls.filter((item) => item !== url))}>
                  <X size={13} aria-hidden="true" />
                </button>
              </li>
            ))}
            {files.map((file, index) => (
              <li key={`${file.name}-${index}`}>
                <Paperclip size={13} aria-hidden="true" />
                <span>{file.name}</span>
                <button type="button" aria-label={`Remove ${file.name}`} onClick={() => setFiles(files.filter((item) => item !== file))}>
                  <X size={13} aria-hidden="true" />
                </button>
              </li>
            ))}
          </ul>
        )}

        <label className="switch">
          <span>
            <strong>Let the community react</strong>
            <small>Fire builds momentum. Ice opens a rethink.</small>
          </span>
          <input type="checkbox" role="switch" checked={form.communityReactionEnabled} onChange={(event) => change('communityReactionEnabled')(event.target.checked)} />
        </label>

        <div className="form__actions">
          <button type="button" className="button button--secondary" disabled={isSending} onClick={save('DRAFT')}>
            {savedPost?.status === 'ACTIVE' ? 'Move back to draft' : 'Save draft'}
          </button>
          <button type="button" className="button button--primary" disabled={isSending} onClick={save('ACTIVE')}>
            {isSending ? 'Working…' : savedPost?.status === 'ACTIVE' ? 'Save changes' : 'Publish idea'}
          </button>
          {savedPost && (
            <>
              <button type="button" className="link-button" onClick={startNew}>New idea</button>
              <button type="button" className="link-button link-button--danger" onClick={remove}>Delete</button>
            </>
          )}
        </div>
        <p className="form__note">Your idea stays yours. Community support never transfers ownership or equity.</p>
      </form>

      {savedPost && (
        <section aria-label="Preview">
          <h2 className="section-title">As saved · {savedPost.status === 'ACTIVE' ? 'Published' : 'Draft'}</h2>
          <PostCard post={savedPost} />
        </section>
      )}

      <section className="card">
        <h2 className="section-title">Your posts</h2>
        {myPosts.length === 0 && <p className="muted">No ideas yet. Your drafts and published ideas will appear here.</p>}
        <ul className="row-list">
          {myPosts.map((post) => (
            <li key={post.postId}>
              <button type="button" onClick={() => open(post)}>
                <span>
                  <strong>{post.title}</strong>
                  <small>{categoryLabel(post.category)} · {post.status} · {post.visibility}</small>
                </span>
                <ArrowUpRight size={15} aria-hidden="true" />
              </button>
            </li>
          ))}
        </ul>
      </section>
    </>
  );
}

export default function SharePostPage() {
  const { currentUser, param, navigate } = useApp();

  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">Every idea starts somewhere.</h1>
        <p className="page__subtitle">It doesn’t need to be perfect. It just needs to be shared.</p>
      </header>
      {currentUser ? (
        <PostEditor postId={param} />
      ) : (
        <EmptyState
          title="Sign in to share an idea"
          message="Your ideas belong to your account."
          actionLabel="Sign in"
          onAction={() => navigate('signin')}
        />
      )}
    </div>
  );
}

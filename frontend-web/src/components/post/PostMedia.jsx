import { Paperclip } from 'lucide-react';
import { mediaSrc } from '../../api';

const IMAGE = /\.(png|jpe?g|gif|webp|svg)$/i;
const VIDEO = /\.mp4$/i;

/** The first image or video is shown large; every other attachment is a link. */
export default function PostMedia({ mediaUrls, title }) {
  const main = mediaUrls.find((url) => IMAGE.test(url) || VIDEO.test(url));
  const others = mediaUrls.filter((url) => url !== main);

  return (
    <>
      {main && (
        <div className="idea-media">
          {VIDEO.test(main) ? (
            // A video bundled with the app has a poster next to it: name-poster.jpg
            <video
              controls
              muted
              playsInline
              preload="metadata"
              poster={main.startsWith('/assets/') ? main.replace(VIDEO, '-poster.jpg') : undefined}
              aria-label={`Video for: ${title}`}
            >
              <source src={mediaSrc(main)} type="video/mp4" />
              Your browser cannot play this video.
            </video>
          ) : (
            <img src={mediaSrc(main)} alt={`Picture for: ${title}`} loading="lazy" />
          )}
        </div>
      )}
      {others.length > 0 && (
        <ul className="attachments">
          {others.map((url, index) => (
            <li key={url}>
              <a href={mediaSrc(url)} target="_blank" rel="noreferrer">
                <Paperclip size={13} aria-hidden="true" />
                Attachment {index + 1} ({url.split('.').pop().toUpperCase()})
              </a>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}

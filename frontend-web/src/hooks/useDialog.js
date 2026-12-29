// Bright Ideas — Hook React personnalisé (useDialog) mutualisant la logique d'état ou d'appel API.
import { useEffect, useRef } from 'react';

const FOCUSABLE = 'a[href], button:not([disabled]), textarea, input, select, [tabindex]:not([tabindex="-1"])';

// Open dialogs, bottom to top: only the top one reacts to the keyboard.
const stack = [];

// Fonction / Composant lockScroll.
function lockScroll() {
  const root = document.documentElement;
  const widthBefore = document.body.offsetWidth;
  root.style.setProperty('--scrollbar-width', '0px');
  root.classList.add('is-scroll-locked');
  // Pad by the freed scrollbar space so the page does not shift sideways.
  const freed = Math.max(0, document.body.offsetWidth - widthBefore);
  root.style.setProperty('--scrollbar-width', `${freed}px`);
}

/**
 * Behaviour shared by the drawer, the modal and the mobile menu: locks page
 * scroll (keeping its position), traps focus, closes on Escape and gives focus
 * back to the element that opened it.
 */
export function useDialog(ref, onClose, isOpen = true) {
  const onCloseRef = useRef(onClose);
  onCloseRef.current = onClose;

  useEffect(() => {
    if (!isOpen) return undefined;
    const node = ref.current;
    const opener = document.activeElement;
    stack.push(node);
    if (stack.length === 1) lockScroll();
    (node.querySelector('[data-autofocus]') ?? node).focus({ preventScroll: true });

    // Gestionnaire onKeyDown.
    const onKeyDown = (event) => {
      if (stack[stack.length - 1] !== node) return;
      if (event.key === 'Escape') {
        onCloseRef.current();
        return;
      }
      if (event.key !== 'Tab') return;
      const items = [...node.querySelectorAll(FOCUSABLE)];
      if (items.length === 0) return;
      const first = items[0];
      const last = items[items.length - 1];
      const inside = node.contains(document.activeElement);
      if (event.shiftKey && (document.activeElement === first || !inside)) {
        event.preventDefault();
        last.focus();
      } else if (!event.shiftKey && (document.activeElement === last || !inside)) {
        event.preventDefault();
        first.focus();
      }
    };
    document.addEventListener('keydown', onKeyDown);

    return () => {
      document.removeEventListener('keydown', onKeyDown);
      stack.splice(stack.indexOf(node), 1);
      if (stack.length === 0) document.documentElement.classList.remove('is-scroll-locked');
      if (opener?.isConnected) opener.focus({ preventScroll: true });
    };
  }, [ref, isOpen]);
}

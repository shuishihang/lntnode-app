/**
 * copyText - copy text to the system clipboard with a WebView-safe fallback
 * chain.
 *
 * The app runs inside the Capacitor Android WebView, where the async
 * `navigator.clipboard.writeText` API is often unavailable or rejected
 * (missing permission / not a secure context), which made every copy button
 * report "复制失败". Chain:
 *   1. navigator.clipboard.writeText (modern browsers, secure contexts)
 *   2. hidden textarea + document.execCommand('copy') (legacy / WebView)
 * The fallback requires the call to happen inside a user gesture handler,
 * which is how every caller uses it (click on a copy button).
 */
export async function copyText(text: string): Promise<void> {
  if (!text) throw new Error('copy: empty text')
  if (navigator.clipboard && window.isSecureContext) {
    try {
      await navigator.clipboard.writeText(text)
      return
    } catch {
      /* fall through to the legacy path */
    }
  }
  const ta = document.createElement('textarea')
  ta.value = text
  ta.setAttribute('readonly', '')
  ta.style.position = 'fixed'
  ta.style.left = '-9999px'
  ta.style.top = '0'
  ta.style.opacity = '0'
  document.body.appendChild(ta)
  ta.focus()
  ta.select()
  ta.setSelectionRange(0, text.length)
  let ok = false
  try {
    ok = document.execCommand('copy')
  } catch {
    ok = false
  }
  document.body.removeChild(ta)
  if (!ok) throw new Error('copy: execCommand failed')
}

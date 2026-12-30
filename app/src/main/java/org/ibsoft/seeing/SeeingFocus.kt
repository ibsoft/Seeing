package org.ibsoft.seeing

/** Presentation-only reader view. Does not extract, persist or change forecast values.
 * Consent dialogs, login and access controls are deliberately left untouched.
 * Applied only when the expected public forecast table is present.
 */
internal object SeeingFocus {
 val script = """
 (() => {
   if (!document.querySelector('#content.astronomy-seeing-wrapper .astronomy-table')) return;
   if (document.getElementById('seeing-focus-style')) return;
   const style = document.createElement('style');
   style.id = 'seeing-focus-style';
   style.textContent = `
     #navigation_scroll_container, .page-header, .footer-background, #to_top,
     .crosslinks, #content > .mobile-ad, #content > [id^="div-gpt-ad-"],
     #content > .bottom-links { display:none !important; }
     #wrapper-main, #wrapper-main > .wrapper, main.main, main.main > .grid,
     #content.astronomy-seeing-wrapper { margin-top:0 !important; padding-top:0 !important; }
     .astronomy-table { max-height:none !important; height:auto !important; overflow-y:visible !important; }
     .astronomy-table thead, .astronomy-table th { position:static !important; }
     #content > .col-12:has(h3) { scroll-margin-top:8px; }
   `;
   document.head.appendChild(style);
   window.scrollTo(0,0);
 })();
 """.trimIndent()
}

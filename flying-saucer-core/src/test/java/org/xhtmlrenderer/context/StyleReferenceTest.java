package org.xhtmlrenderer.context;

import org.junit.jupiter.api.Test;
import org.xhtmlrenderer.css.sheet.StylesheetInfo;
import org.xhtmlrenderer.extend.UserAgentCallback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.xhtmlrenderer.css.sheet.StylesheetInfo.Origin.AUTHOR;
import static org.xhtmlrenderer.css.sheet.StylesheetInfo.mediaTypes;

class StyleReferenceTest {
    @Test
    void resolvesExternalStylesheetUriThroughUserAgent() {
        UserAgentCallback userAgent = mock(UserAgentCallback.class);
        when(userAgent.resolveURI("style.css")).thenReturn("custom:/html/style.css");
        StyleReference reference = new StyleReference(userAgent);

        StylesheetInfo resolved = reference.resolveStylesheetUri(
                new StylesheetInfo(AUTHOR, "style.css", mediaTypes("screen"), null));

        assertThat(resolved.getUri()).isEqualTo("custom:/html/style.css");
        assertThat(resolved.getOrigin()).isEqualTo(AUTHOR);
        assertThat(resolved.getMedia()).containsExactly("screen");
        assertThat(resolved.getContent()).isEmpty();
    }

    @Test
    void doesNotResolveInlineStylesheetUri() {
        UserAgentCallback userAgent = mock(UserAgentCallback.class);
        StyleReference reference = new StyleReference(userAgent);
        StylesheetInfo inline = new StylesheetInfo(AUTHOR, "inline:1", mediaTypes(""), "p { color: red }");

        assertThat(reference.resolveStylesheetUri(inline)).isSameAs(inline);
    }
}

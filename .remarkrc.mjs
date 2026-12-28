import remarkFrontmatter from 'remark-frontmatter';
import remarkMdx from 'remark-mdx';
import remarkGfm from 'remark-gfm';
import remarkPresetLintRecommended from 'remark-preset-lint-recommended';
import remarkNoInlineCodeFences from './src/plugins/remark-no-inline-code-fences.mjs';
import remarkNoHtmlLinks from './src/plugins/remark-no-html-links.mjs';
import remarkForceRootRelative from './src/plugins/remark-force-root-relative.mjs';
import remarkLintNoLiteralUrls from 'remark-lint-no-literal-urls';

export default {
    plugins: [
        remarkFrontmatter,
        remarkMdx,
        remarkGfm,
        remarkPresetLintRecommended,
        [remarkLintNoLiteralUrls, false],
        remarkNoInlineCodeFences,
        remarkNoHtmlLinks,
        remarkForceRootRelative,
    ],
};

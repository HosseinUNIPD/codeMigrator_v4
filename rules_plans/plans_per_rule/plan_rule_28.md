# Rule 28: Style Management Cleanup (Optional)

## Detection Patterns

```bash
# Find files with inline style attributes
grep -r 'style="' --include="*.{html,jsp,xhtml}" /path/to/project

# Find duplicate/repeating inline styles
grep -rh 'style="' --include="*.{html,jsp,xhtml}" | sort | uniq -c | sort -rn

# Identify CSS files for consolidation
find . -name "*.css" -type f
```

## Transformations

### 1. Extract Inline Styles to CSS Classes

**Pattern**: `style="property: value;"` → CSS class with semantic name
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:13-18`
**Reference**: https://cssguidelin.es/

**AFTER**:
```html
<!-- HTML -->
<img class="header-icon" src="../pictures/ssms_48.png" />
<span class="header-title">Smart Security Management Server</span>

<div class="header-logo-container">
  <img class="header-logo" src="../pictures/logo.png" />
</div>
```

```css
/* styles.css */
.header-icon {
  vertical-align: middle;
  width: 48px;
  height: 48px;
}

.header-title {
  vertical-align: middle;
}

.header-logo-container {
  text-align: right;
}

.header-logo {
  vertical-align: middle;
}
```

### 2. Convert Repeated Inline Styles to Reusable Classes

**Pattern**: Duplicate style declarations → Single CSS class
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:31-33`
**Reference**: https://cssguidelin.es/

**AFTER**:
```html
<!-- HTML -->
<p class="error-message">Internal Server Error</p>
<a href="../index.jsp" class="error-message error-message--link">Back to main page</a>
```

```css
/* styles.css - BEM-style naming */
.error-message {
  color: white;
  font-family: arial, verdana;
  margin-top: 5px;
  padding-top: 0px;
  margin-left: 30px;
  font-weight: normal;
}

.error-message--link {
  color: white;
}
```

### 3. Extract Complex Inline Background Styles

**Pattern**: `style="background-image: ...; background-repeat: ...; ..."` → CSS class
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:28-29`

**AFTER**:
```html
<!-- HTML -->
<div id="menu4" class="error error-banner">
  <p class="error-banner__text">Internal Server Error</p>
</div>
```

```css
/* styles.css */
.error-banner {
  background-image: url(../pictures/error_back.jpg);
  background-repeat: repeat-x;
  margin-top: 3px;
}

.error-banner__text {
  color: white;
  font-family: arial, verdana;
  margin-top: 5px;
  padding-top: 0px;
  margin-left: 30px;
  font-weight: normal;
}
```

### 4. Consolidate Layout Positioning Styles

**Pattern**: `style="width: ...; position: ...; height: ..."` → Layout class
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:42-43`

**AFTER**:
```html
<!-- HTML -->
<div class="error-content-layer">
  <table class="error-content-table" align="center">
    <!-- content -->
  </table>
</div>
```

```css
/* styles.css */
.error-content-layer {
  width: 100%;
  position: relative;
  height: 600px;
}

.error-content-table {
  width: 600px;
  margin-top: 150px;
}
```

### 5. Extract Typography Inline Styles to Semantic Classes

**Pattern**: Font/text inline styles → Typography classes
**Source**: `/input_repos/kernelWithDependentLibraries/kernel/kernel-mgt/src/META-INF/resources/noauth/error_en.html:47-50`

**AFTER**:
```html
<!-- HTML -->
<p class="error-code">Error: 500</p>
<p class="error-description">
  An unexpected error occurred. <br />
  If the problem persists,<br />
  please contact an administrator.
</p>
```

```css
/* styles.css */
.error-code {
  font-family: Arial;
  font-size: 20px;
  font-weight: bold;
  color: #cc3333;
  margin-bottom: 0px;
  padding-bottom: 0px;
}

.error-description {
  margin-top: 0px;
  padding-top: 0px;
  font-family: Arial;
  font-size: 20px;
  font-weight: normal;
  color: black;
}
```

### 6. Apply BEM Naming Convention for Consistency

**Pattern**: Generic class names → BEM-structured names
**Reference**: https://cssguidelin.es/

**AFTER**:
```css
/* Block */
.error-page { }

/* Element */
.error-page__header { }
.error-page__banner { }
.error-page__content { }
.error-page__footer { }

/* Modifier */
.error-page--500 { }
.error-page--404 { }
```

## CSS Organization Best Practices

**Source**: https://cssguidelin.es/

### File Structure
```
/styles
  /base          - Reset, typography, global styles
  /components    - Buttons, forms, cards
  /layout        - Header, footer, grid
  /pages         - Page-specific styles
```

### Formatting Standards
- Use two-space indentation
- One selector per line
- One declaration per line
- Space after colons
- Always include trailing semicolons
- Use hyphen-delimited class names

### Class Naming Rules
- `.block` - Standalone component
- `.block__element` - Child of block
- `.block--modifier` - Variant of block
- Separate multiple classes with two spaces in HTML

## Documentation

- CSS Guidelines: https://cssguidelin.es/
- BEM Methodology: http://getbem.com/
- CSS Naming Conventions: https://www.freecodecamp.org/news/css-naming-conventions-that-will-save-you-hours-of-debugging-35cea737d849/

## Actions

1. Identify all HTML/JSP/XHTML files with inline `style=` attributes
2. Group duplicate inline styles and create reusable CSS classes
3. Apply BEM naming convention to new CSS classes
4. Create or update external CSS files with extracted styles
5. Replace inline `style=` attributes with semantic `class=` references
6. Consolidate CSS files if multiple stylesheets contain similar styles
7. Validate HTML still renders correctly after style extraction
8. Remove unused inline styles and verify no visual regressions

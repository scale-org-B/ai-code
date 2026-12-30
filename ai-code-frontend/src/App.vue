<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
</script>

<template>
  <BasicLayout />
</template>

<style>
:root {
  --app-bg: #050609;
  --app-surface: rgba(14, 17, 24, 0.82);
  --app-surface-solid: #0e1118;
  --app-surface-soft: rgba(255, 255, 255, 0.055);
  --app-border: rgba(238, 244, 255, 0.12);
  --app-border-strong: rgba(238, 244, 255, 0.2);
  --app-text: #f5f7fb;
  --app-muted: rgba(232, 238, 255, 0.62);
  --app-subtle: rgba(232, 238, 255, 0.42);
  --app-accent: #9fc4ff;
  --app-accent-strong: #ffffff;
}

* {
  box-sizing: border-box;
}

html,
body,
#app {
  min-height: 100%;
}

body {
  margin: 0;
  padding: 0;
  overflow-x: hidden;
  color: var(--app-text);
  background: var(--app-bg);
  font-family:
    Inter, ui-sans-serif, -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC",
    "Microsoft YaHei", sans-serif;
  font-feature-settings: "calt", "kern", "liga", "ss03";
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

a {
  color: inherit;
}

.ant-btn {
  border-radius: 12px;
  font-weight: 600;
  transition:
    transform 0.2s ease,
    border-color 0.2s ease,
    background 0.2s ease;
}

.ant-btn-primary {
  border: 0;
  color: #050609;
  background: linear-gradient(135deg, #ffffff, #b9d2ff);
  box-shadow: none;
}

.ant-btn-primary:hover,
.ant-btn-primary:focus {
  transform: translateY(-1px);
  color: #050609;
  background: linear-gradient(135deg, #ffffff, #dbe7ff);
}

.ant-card,
.ant-modal-content,
.ant-dropdown-menu {
  color: var(--app-text);
  border: 1px solid var(--app-border);
  background: rgba(14, 17, 24, 0.94);
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.34);
  backdrop-filter: blur(18px);
}

.ant-card {
  border-radius: 20px;
}

.ant-input,
.ant-input-affix-wrapper,
.ant-select-selector {
  color: var(--app-text);
  border-color: var(--app-border) !important;
  border-radius: 12px !important;
  background: var(--app-surface-soft) !important;
}

.ant-input::placeholder,
.ant-input-affix-wrapper input::placeholder {
  color: var(--app-subtle);
}

.ant-input:focus,
.ant-input-affix-wrapper-focused,
.ant-select-focused .ant-select-selector {
  border-color: rgba(159, 196, 255, 0.54) !important;
  box-shadow: none !important;
}

.ant-table {
  color: var(--app-text);
  border-radius: 16px;
  overflow: hidden;
  background: transparent;
}

.ant-table-thead > tr > th {
  color: var(--app-muted);
  border-bottom-color: var(--app-border);
  background: rgba(255, 255, 255, 0.05);
}

.ant-table-tbody > tr > td {
  color: var(--app-text);
  border-bottom-color: var(--app-border);
  background: rgba(14, 17, 24, 0.74);
}

.ant-table-tbody > tr:hover > td {
  background: rgba(255, 255, 255, 0.07) !important;
}

.ant-modal-header {
  border-bottom: 1px solid var(--app-border);
  background: transparent;
}

.ant-modal-title,
.ant-form-item-label > label {
  color: var(--app-text);
}
</style>

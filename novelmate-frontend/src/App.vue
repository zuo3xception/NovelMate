<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup lang="ts">
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
</script>

<style>
#app {
  width: 100%;
  height: 100vh;
}

/* 全息投影风格全局样式 - 增强亮度 */
body {
  background: linear-gradient(135deg, #0c1220 0%, #101d30 50%, #0a1424 100%);
  color: #7cc4ff;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, sans-serif;
  min-height: 100vh;
}

/* ========== Element Plus 深色主题覆盖 ========== */

/* Card 卡片 */
.el-card {
  background: rgba(100, 180, 255, 0.08) !important;
  border: 1px solid rgba(100, 180, 255, 0.4) !important;
  color: #7cc4ff !important;
  box-shadow: 0 0 25px rgba(100, 180, 255, 0.15) !important;
}

.el-card__header {
  border-bottom: 1px solid rgba(100, 180, 255, 0.3) !important;
  color: #7cc4ff !important;
}

/* Button 按钮 */
.el-button--primary {
  background: rgba(100, 180, 255, 0.25) !important;
  border: 1px solid rgba(100, 180, 255, 0.6) !important;
  color: #7cc4ff !important;
}

.el-button--primary:hover {
  background: rgba(100, 180, 255, 0.35) !important;
  border-color: rgba(100, 180, 255, 0.8) !important;
  box-shadow: 0 0 20px rgba(100, 180, 255, 0.4) !important;
}

.el-button--default {
  background: rgba(100, 180, 255, 0.1) !important;
  border: 1px solid rgba(100, 180, 255, 0.4) !important;
  color: #7cc4ff !important;
}

.el-button--default:hover {
  background: rgba(100, 180, 255, 0.18) !important;
  border-color: rgba(100, 180, 255, 0.6) !important;
  color: #8fd0ff !important;
}

/* Input 输入框 */
.el-input__wrapper {
  background: rgba(100, 180, 255, 0.1) !important;
  border: 1px solid rgba(100, 180, 255, 0.4) !important;
  box-shadow: none !important;
  border-radius: 6px !important;
}

.el-input__wrapper:hover,
.el-input__wrapper:focus,
.el-input__wrapper.is-focus {
  border-color: rgba(100, 180, 255, 0.6) !important;
  box-shadow: 0 0 15px rgba(100, 180, 255, 0.2) !important;
}

.el-input__inner {
  color: #8fd0ff !important;
}

.el-input__inner::placeholder {
  color: rgba(100, 180, 255, 0.5) !important;
}

/* Form 表单 */
.el-form-item__label {
  color: rgba(100, 180, 255, 0.8) !important;
  font-weight: 500;
}

.el-form-item__error {
  color: #ff8888 !important;
}

/* Select 选择器 - 重要：下拉框样式 */
.el-select {
  --el-fill-color-blank: transparent !important;
  --el-border-color: rgba(100, 180, 255, 0.4) !important;
  --el-border-color-hover: rgba(100, 180, 255, 0.6) !important;
  --el-text-color-placeholder: rgba(100, 180, 255, 0.5) !important;
  --el-text-color-regular: #8fd0ff !important;
}

.el-select .el-input__wrapper {
  background-color: rgba(12, 20, 35, 0.9) !important;
  border: 1px solid rgba(100, 180, 255, 0.45) !important;
  box-shadow: none !important;
  border-radius: 6px !important;
}

.el-select .el-input__wrapper:hover {
  border-color: rgba(100, 180, 255, 0.65) !important;
  box-shadow: none !important;
}

.el-select .el-input__wrapper.is-focus,
.el-select .el-input__wrapper:focus {
  border-color: rgba(100, 180, 255, 0.7) !important;
  box-shadow: 0 0 12px rgba(100, 180, 255, 0.2) !important;
}

.el-select .el-input__inner {
  color: #8fd0ff !important;
}

.el-select .el-input__inner::placeholder {
  color: rgba(100, 180, 255, 0.55) !important;
}

.el-select .el-input__suffix {
  color: rgba(100, 180, 255, 0.7) !important;
}

.el-select .el-input__suffix .el-icon {
  color: rgba(100, 180, 255, 0.7) !important;
}

.el-select .el-input__suffix:hover .el-icon {
  color: #8fd0ff !important;
}

/* Select 下拉弹出层 - 全局覆盖 */
.el-select__popper,
.el-popper,
.el-popper.is-light,
.el-select-dropdown,
.el-select-dropdown__wrap {
  background: rgba(12, 20, 35, 0.98) !important;
  border: 1px solid rgba(100, 180, 255, 0.4) !important;
  box-shadow: 0 0 30px rgba(100, 180, 255, 0.25) !important;
}

.el-select-dropdown__list {
  background: transparent !important;
}

.el-select-dropdown__item {
  color: rgba(100, 180, 255, 0.85) !important;
  background: transparent !important;
}

.el-select-dropdown__item:hover,
.el-select-dropdown__item.hover {
  background: rgba(100, 180, 255, 0.18) !important;
  color: #8fd0ff !important;
}

.el-select-dropdown__item.selected {
  color: #8fd0ff !important;
  background: rgba(100, 180, 255, 0.25) !important;
  font-weight: 600;
}

.el-select-dropdown__item.is-disabled {
  color: rgba(100, 180, 255, 0.35) !important;
}

/* Popper 箭头 */
.el-popper .el-popper__arrow::before,
.el-popper.is-light .el-popper__arrow::before {
  background: rgba(12, 20, 35, 0.98) !important;
  border-color: rgba(100, 180, 255, 0.4) !important;
}

/* Dialog 对话框 */
.el-dialog {
  background: linear-gradient(180deg, rgba(15, 25, 45, 0.98) 0%, rgba(10, 18, 35, 0.98) 100%) !important;
  border: 1px solid rgba(100, 180, 255, 0.5) !important;
  border-radius: 12px !important;
  box-shadow: 0 0 50px rgba(100, 180, 255, 0.25), 0 0 100px rgba(100, 180, 255, 0.1) !important;
}

.el-dialog__header {
  border-bottom: 1px solid rgba(100, 180, 255, 0.3) !important;
  padding: 18px 20px !important;
}

.el-dialog__title {
  color: #8fd0ff !important;
  font-weight: 600;
  letter-spacing: 1px;
}

.el-dialog__headerbtn .el-dialog__close {
  color: rgba(100, 180, 255, 0.6) !important;
}

.el-dialog__headerbtn:hover .el-dialog__close {
  color: #8fd0ff !important;
}

.el-dialog__body {
  padding: 25px 20px !important;
  color: rgba(100, 180, 255, 0.9) !important;
}

.el-dialog__footer {
  border-top: 1px solid rgba(100, 180, 255, 0.3) !important;
  padding: 15px 20px !important;
}

/* Message Box */
.el-message-box {
  background: linear-gradient(180deg, rgba(15, 25, 45, 0.98) 0%, rgba(10, 18, 35, 0.98) 100%) !important;
  border: 1px solid rgba(100, 180, 255, 0.5) !important;
  box-shadow: 0 0 50px rgba(100, 180, 255, 0.25) !important;
}

.el-message-box__title {
  color: #8fd0ff !important;
}

.el-message-box__content {
  color: rgba(100, 180, 255, 0.9) !important;
}

/* Table 表格 */
.el-table {
  background: transparent !important;
  color: #7cc4ff !important;
}

.el-table th,
.el-table td {
  background: transparent !important;
  border-bottom: 1px solid rgba(100, 180, 255, 0.3) !important;
  color: #7cc4ff !important;
}

.el-table--enable-row-hover .el-table__body tr:hover > td {
  background: rgba(100, 180, 255, 0.1) !important;
}

/* Menu 菜单 */
.el-menu {
  background: transparent !important;
  border: none !important;
}

.el-menu-item {
  color: rgba(100, 180, 255, 0.8) !important;
}

.el-menu-item:hover,
.el-menu-item.is-active {
  background: rgba(100, 180, 255, 0.15) !important;
  color: #8fd0ff !important;
}

/* Tabs 标签页 */
.el-tabs__item {
  color: rgba(100, 180, 255, 0.7) !important;
}

.el-tabs__item.is-active {
  color: #8fd0ff !important;
}

.el-tabs__nav-wrap::after {
  background-color: rgba(100, 180, 255, 0.3) !important;
}

.el-tabs__active-bar {
  background-color: #7cc4ff !important;
}

/* Message 消息提示 */
.el-message {
  background: rgba(15, 25, 45, 0.98) !important;
  border: 1px solid rgba(100, 180, 255, 0.4) !important;
  box-shadow: 0 0 25px rgba(100, 180, 255, 0.2) !important;
}

.el-message__content {
  color: #8fd0ff !important;
}

.el-message--success .el-message__icon {
  color: #67c23a !important;
}

.el-message--error .el-message__icon {
  color: #f56c6c !important;
}

/* Textarea 多行文本框 */
.el-textarea__inner {
  background: rgba(100, 180, 255, 0.1) !important;
  border: 1px solid rgba(100, 180, 255, 0.4) !important;
  color: #8fd0ff !important;
  box-shadow: none !important;
}

.el-textarea__inner:hover,
.el-textarea__inner:focus {
  border-color: rgba(100, 180, 255, 0.6) !important;
}

.el-textarea__inner::placeholder {
  color: rgba(100, 180, 255, 0.5) !important;
}

/* ========== 遮罩层 ========== */
.el-overlay {
  background-color: rgba(5, 12, 25, 0.85) !important;
  backdrop-filter: blur(6px);
}

/* ========== 自定义下拉框样式 ========== */
.dark-select-dropdown {
  background: rgba(12, 20, 35, 0.99) !important;
  border: 1px solid rgba(100, 180, 255, 0.5) !important;
  box-shadow: 0 0 40px rgba(100, 180, 255, 0.3) !important;
}

.dark-select-dropdown .el-select-dropdown__list {
  background: transparent !important;
}

.dark-select-dropdown .el-select-dropdown__item {
  color: rgba(100, 180, 255, 0.85) !important;
  background: transparent !important;
}

.dark-select-dropdown .el-select-dropdown__item:hover,
.dark-select-dropdown .el-select-dropdown__item.hover {
  background: rgba(100, 180, 255, 0.18) !important;
  color: #8fd0ff !important;
}

.dark-select-dropdown .el-select-dropdown__item.selected {
  color: #8fd0ff !important;
  background: rgba(100, 180, 255, 0.25) !important;
}

.dark-select-dropdown .el-popper__arrow::before {
  background: rgba(12, 20, 35, 0.99) !important;
  border-color: rgba(100, 180, 255, 0.5) !important;
}

/* ========== 全局增强 ========== */
::selection {
  background: rgba(100, 180, 255, 0.3);
  color: #fff;
}
</style>
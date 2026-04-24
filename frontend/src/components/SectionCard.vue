<template>
  <section class="section-card">
    <header class="section-head">
      <div>
        <p class="section-eyebrow">{{ eyebrow }}</p>
        <h3>{{ title }}</h3>
      </div>
      <slot name="extra" />
    </header>
    <div class="section-body">
      <slot />
    </div>
  </section>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    required: true,
  },
  eyebrow: {
    type: String,
    default: '模块',
  },
});
</script>

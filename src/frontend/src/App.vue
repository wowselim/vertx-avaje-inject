<script setup lang="ts"></script>

<template>
  <div>
    <router-link :to="(resolve) => resolve('home')">Home</router-link>
    <router-link :to="(resolve) => resolve('about')">About</router-link>
    <router-view />
  </div>
</template>

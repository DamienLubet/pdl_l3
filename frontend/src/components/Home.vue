<script setup lang="ts">
import { ref } from 'vue';
import router from "@/router";
import { api } from '@/http-api';
import { ImageType } from '@/image'
import Image from './Image.vue';
import { inject } from 'vue'

// La méthode inject permet de récupérer une valeur définie (et 'provided') par la vue App.vue, sans avoir à passer la valeur en props
const userLogged = inject('user-logged')

const selectedId = ref(-1);
const imageList = ref<ImageType[]>([]);
getImageList();

function getImageList() {
  api.getImageList().then((data) => {
    imageList.value = data;
  }).catch(e => {
    console.log(e.message);
  });
}

function showImage(id: number) {
  router.push({ name: 'options', params: { id: id } })
}


</script>

<template>
  <div class="container">
    <h3>Choose an image</h3>
    <div>
      <select v-model="selectedId">
        <option v-for="image in imageList" :value="image.id" :key="image.id">{{ image.name }}</option>
      </select>
      <Image v-if="selectedId !== -1" :key="selectedId" :id="selectedId" style="cursor: pointer"
        @click="showImage(selectedId)" />
    </div>
  </div>
</template>

<style scoped>
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 30vw;
  height: 50vh;
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.37);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  color: black;
}
</style>

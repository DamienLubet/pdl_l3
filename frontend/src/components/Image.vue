<script setup lang="ts">
import { defineProps, inject } from 'vue';
import { api } from '@/http-api';

const props = defineProps<{ id: number }>()
console.log("getting id: " + props.id);

const sessionToken: any = inject('session-token')
const sessionTokenValue: string = sessionToken.sessionToken._value;
console.log("token :", sessionTokenValue);


api.getImage(props.id, sessionTokenValue)
  .then((data: Blob) => {
    const reader = new window.FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      const imgElt = document.getElementById("gallery-" + props.id);
      if (imgElt !== null && reader.result as string) {
        imgElt.setAttribute("src", (reader.result as string));

      }
    };
  })
  .catch(e => {
    console.log(e.message);
  });
</script>

<template>
  <div>
    <img style="width: 25vw; height: 15vw; border-radius: 10px; margin: 0.2vw;" :id="'gallery-' + id">


  </div>
</template>

<style></style>
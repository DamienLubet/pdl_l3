<script setup lang="ts">
import { defineProps, ref, inject, provide } from 'vue'
import { api } from '@/http-api';
import { ImageType } from '@/image'
import Image from './Image.vue';
import router from "@/router";
import { UserType } from '@/user';


const props = defineProps<{ user: String }>()

const imageList = ref<ImageType[]>([]);
const userInfo = ref<UserType>();

function showImage(id: number) {
    router.push({ name: 'options', params: { id: id } })
}
api.getImageList()
    .then((data) => {
        imageList.value = data;
    })
    .catch(e => {
        console.log(e.message);
    });
api.getUserInfos(props.user)
    .then((data) => {
        console.log(data);
        userInfo.value = data;
    })
    .catch(e => {
        console.log(e);
    })

</script>

<template>
    <div class="container">
        <h1>Images</h1>
        <div
            style="display: grid; align-items: center;  grid-template-columns: repeat(5, 1fr); grid-gap: 1vw; width: 100%; margin-left: 2vw">
            <Image style="cursor: pointer; width: 11vw; height: 11vh;" v-for="img in imageList" :id="img.id" :key="img.id"
                @click="showImage(img.id)" />
        </div>
    </div>
</template>

<style scoped>
.container {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 70vw;
    background: rgba(255, 255, 255, 0.25);
    box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.37);
    backdrop-filter: blur(4px);
    -webkit-backdrop-filter: blur(4px);
    border-radius: 10px;
    border: 1px solid rgba(255, 255, 255, 0.18);
    color: black;
    padding-bottom: 2vh;
    margin-bottom: 10vh;
}
</style>

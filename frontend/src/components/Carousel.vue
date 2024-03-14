<script setup lang="ts">
import { ref } from 'vue'
import { api } from '@/http-api';
import { ImageType } from '@/image'
import Image from './Image.vue';
import router from "@/router";

const imageList = ref<ImageType[]>([]);
const displayedIndexs = ref<number[]>([]);
const sizeCarousel = ref<number>(2);
api.getImageList()
    .then((data) => {
        imageList.value = data;
        console.log("TTTTT");
        console.log(imageList.value[0]);
        // initialize carousel indexes
        for (let i = 0; i < sizeCarousel.value; i++) {
            if (i >= imageList.value.length) {
                break;
            }
            displayedIndexs.value.push(i % imageList.value.length);
        }
    })
    .catch(e => {
        console.log(e.message);
    });

function changeIndex(delta: number) {

    if (displayedIndexs.value[0] + delta < 0 ||
        (displayedIndexs.value[displayedIndexs.value.length - 1] + delta >= imageList.value.length)) {
        return;
    }
    for (let i = 0; i < displayedIndexs.value.length; i++) {
        displayedIndexs.value[i] += delta;
    }
    console.log(displayedIndexs.value)
}

function showImage(id: number) {
  router.push({ name: 'options', params: { id: id } })
}

</script>

<template>
    <div id="carousel" style="display: flex; flex-direction: column; align-items: center; justify-content: start;">

        <h3 style="color: black;">Carousel</h3>
        <p>Click onto an image to open the options</p>
        <div id="imagesContainer" style=" width: 60vw; height: 35vh; position: relative; display: flex; flex-direction: row;
    align-items: center; justify-content: center;  color: white; ">
            <button class="boutonCarrousel" style="margin-right: -4vw;" @click="changeIndex(-1)">
                &lt;
            </button>
            <Image style="cursor: pointer" v-for="index in displayedIndexs" :id="imageList[index].id" :key="imageList[index].id" @click="showImage(imageList[index].id)"/>
            <button class="boutonCarrousel" style="margin-left: -4vw;" @click="changeIndex(1)">&gt</button>
        </div>

    </div>
</template>

<style scoped>
.boutonCarrousel {
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    color: black;
    width: 3.5vw;
    height: 3vw;
    z-index: 2;
    font-size: 2vw;
    border: none;
    cursor: pointer;

    background-color: white;
    transition-duration: 0.3s;
}

.boutonCarrousel:hover {
    transform: scale(90%);
}

.boutonCarrousel:active {
    transform: scale(80%);
}
</style>

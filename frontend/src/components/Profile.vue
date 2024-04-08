<script setup lang="ts">
import { defineProps, ref, inject, provide } from 'vue';
import { api } from '@/http-api';
import { ImageType } from '@/image';
import Image from './Image.vue';
import router from "@/router";
import { UserType } from '@/user';




const props = defineProps<{ user: String }>()

const imageList = ref<ImageType[]>([]);
const userInfo = ref<UserType>();
function showImage(id: number) {
    router.push({ name: 'options', params: { id: id } })
}

const { userLoggedIn, updateUserLogged } = inject<{ userLoggedIn: String; updateUserLogged: (user: String) => void }>('user-logged')!;
const { loggedIn, updateLoggedIn } = inject<{ loggedIn: boolean; updateLoggedIn: (user: boolean) => void }>('logged-in')!

function logOut() {
    updateLoggedIn(false);
    updateUserLogged('');
}

if (props.user != "Guest") {
    api.getUserImageList(props.user)
        .then((data) => {
            console.log(data);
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
}


</script>

<template>
    <div v-if="userInfo != undefined" class="container" style="margin-bottom: 3vh;">
        <h1>Infos</h1>
        <div
            style="display: flex; border-radius: 15px; border: 1px solid white; width: 50%; align-items: center; justify-content: center;">
            <div style="width: 33%; border-right: 1px solid white">
                <p>{{ imageList.length }}</p>
                <p>images</p>
            </div>
            <div style="width: 33%;  border-right: 1px solid white">
                <p>{{ new Date(parseInt(userInfo?.timestamp_creation!)).toLocaleDateString() }}</p>
                <p>Account creation</p>
            </div>
            <div style="width: 33%">
                <p>{{ userInfo?.credits }}</p>
                <p>Credits</p>
            </div>
        </div>
    </div>
    <div v-if="userInfo != undefined" class="container">
        <h1>Images of {{ props.user }}</h1>

        <div
            style="display: grid; align-items: center;  grid-template-columns: repeat(3, 1fr); grid-gap: 2vw; width: 100%">
            <Image style="cursor: pointer; width: 18vw" v-for="img in imageList" :id="img.id" :key="img.id"
                @click="showImage(img.id)" />
        </div>
    </div>
    <div v-if="userInfo == undefined" class="container">


        <h1>You can't upload an image when logged as a guest</h1>
        <p @click="logOut" style="text-decoration: underline; cursor: pointer">Go back to login screen</p>
    </div>
</template>

<style scoped>
.container {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 60vw;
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

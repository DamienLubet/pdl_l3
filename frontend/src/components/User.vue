<script setup lang="ts">
import { ref } from 'vue';
import { api } from '@/http-api';
import { UserType } from '@/user';
import router from "@/router";

const props = defineProps<{ user: String }>()
const userList = ref<UserType[]>();

api.getUserList().then((data) => {
        userList.value = data;
    }).catch(e => {
        console.log(e.message);
    });

function showImage(username: string) {
    console.log("change de page");
    router.push({ name: 'profile', params: { user: username } })
}

</script>


<template>
    <div class="container">
        <h1>Utilisateurs enregistrés</h1>
        <div
            style="display: grid; align-items: center;  grid-template-columns: repeat(5, 1fr); grid-gap: 1vw; width: 100%; margin-left: 2vw">
            <div 
                v-for="user in userList" :id="user.username" :key="user.username"
                @click="showImage(user.username)"
                style="cursor: pointer; width: 11vw; height: 11vh; border: 1px solid #ccc; display: flex; justify-content: center; align-items: center;">
                {{ user.username }}
            </div>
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
<script setup lang="ts">
import { ref } from 'vue';
import { api } from '@/http-api';
import { UserType } from '@/user';
import router from "@/router";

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
        <h1>Registered users</h1>
        <div
            style="display: grid; align-items: center;  grid-template-columns: repeat(5, 1fr); grid-gap: 1vw; width: 100%; margin-left: 2vw">
            <div v-for="user in userList" :id="user.username" :key="user.username" @click="showImage(user.username)"
                style="cursor: pointer; width: 11vw; height: 20vh; border: 1px solid black; display: flex; flex-direction: column; align-items: center;">
                <svg class="w-6 h-6 text-gray-800 dark:text-white" aria-hidden="true" xmlns="http://www.w3.org/2000/svg"
                    width="100px" fill="currentColor" viewBox="0 0 24 24">
                    <path fill-rule="evenodd"
                        d="M12 4a4 4 0 1 0 0 8 4 4 0 0 0 0-8Zm-2 9a4 4 0 0 0-4 4v1a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2v-1a4 4 0 0 0-4-4h-4Z"
                        clip-rule="evenodd" />
                </svg>
                <div>{{ user.username }}</div>
                <div>{{ user.credits }} credits</div>
                <div>Joined on {{ new Date(parseInt(user.timestamp_creation)).toLocaleDateString() }}</div>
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

.hover-underline:hover {
    text-decoration: underline;
}
</style>
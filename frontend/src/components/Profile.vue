<script setup lang="ts">
import { defineProps, ref, inject, provide } from 'vue';
import { api } from '@/http-api';
import { ImageType } from '@/image';
import Image from './Image.vue';
import router from "@/router";
import { UserType } from '@/user';
import { useToast } from 'vue-toastification';

const toast = useToast();



const props = defineProps<{ user: String }>()

const imageList = ref<ImageType[]>([]);
const userInfo = ref<UserType>();
// const watermarkInput = ref<String>;
const user = ref<String>;
const watermarkInput = ref<string>("");
const editingWatermark = ref<boolean>(false);


function showImage(id: number) {
    router.push({ name: 'options', params: { id: id } })
}

const { userLoggedIn, updateUserLogged } = inject<{ userLoggedIn: String; updateUserLogged: (user: String) => void }>('user-logged')!;
const { loggedIn, updateLoggedIn } = inject<{ loggedIn: boolean; updateLoggedIn: (user: boolean) => void }>('logged-in')!
const sessionToken: any = inject('session-token')
const sessionTokenValue: string = sessionToken.sessionToken._value;

function logOut() {
    updateLoggedIn(false);
    updateUserLogged('');
}

function refreshUserInfos() {
    api.getUserInfos(props.user)
        .then((data) => {
            console.log(data);
            userInfo.value = data;
            // On initialise l'input à la valeur actuelle du watermark, pour bien avoir la sensation de la modifier, pas d'en créer une nouvelle non plus
            watermarkInput.value = userInfo.value.watermark;
        })
        .catch(e => {
            console.log(e);
        })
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
    refreshUserInfos();
}

function toggleWatermarkInput() {
    editingWatermark.value = !editingWatermark.value;
}

function changeWatermark(user: string | undefined, watermark: string) {
    // checking watermark is different from the one we had before, otherwise we would be sending an useless request
    if (watermark == userInfo.value?.watermark) {
        editingWatermark.value = false;
        return;
    }
    if (user) {
        api.setWatermark(user, watermark, sessionTokenValue)
            .then((data) => {
                console.log(data);
                refreshUserInfos();
                toast.success("Successfully updated your watermark")
                editingWatermark.value = false;
            })
            .catch(e => {
                console.log(e.message);
            })
    }

}

function deleteAccount() {
    api.deleteAccount(sessionTokenValue)
        .then((data) => {
            console.log(data);
            router.push('/');
            toast.success("Goodbye " + props.user + ", we deleted your account");
            logOut();
        })
        .catch(e => {
            console.log(e.message);
        })
}

</script>

<template>
    <div v-if="userInfo != undefined" class="container" style="margin-bottom: 3vh;">
        <h1>Infos</h1>
        <div
            style="display: flex; border-radius: 15px; border: 1px solid white; width: 70%; align-items: center; justify-content: center;">
            <div style="width: 25%; border-right: 1px solid white;">
                <p>{{ imageList.length }}</p>
                <p>images</p>
            </div>
            <div style="width: 25%;  border-right: 1px solid white">
                <p>{{ new Date(parseInt(userInfo?.timestamp_creation!)).toLocaleDateString() }}</p>
                <p>Account creation</p>
            </div>
            <div style="width: 25%;  border-right: 1px solid white">
                <div class="watermarkInputDiv" v-if="editingWatermark">
                    <input type="text" v-model="watermarkInput" placeholder="New Watermark">
                    <button @click="changeWatermark(userInfo?.username!, watermarkInput)">OK</button>
                </div>
                <div class="watermarkInputDiv" v-else>
                    <input disabled type="text" :value=userInfo?.watermark placeholder="New Watermark">
                    <button :disabled='userLoggedIn != $props.user' @click="toggleWatermarkInput">
                        <svg xmlns="http://www.w3.org/2000/svg" width="16px" viewBox="0 0 512 512">
                            <path
                                d="M471.6 21.7c-21.9-21.9-57.3-21.9-79.2 0L362.3 51.7l97.9 97.9 30.1-30.1c21.9-21.9 21.9-57.3 0-79.2L471.6 21.7zm-299.2 220c-6.1 6.1-10.8 13.6-13.5 21.9l-29.6 88.8c-2.9 8.6-.6 18.1 5.8 24.6s15.9 8.7 24.6 5.8l88.8-29.6c8.2-2.7 15.7-7.4 21.9-13.5L437.7 172.3 339.7 74.3 172.4 241.7zM96 64C43 64 0 107 0 160V416c0 53 43 96 96 96H352c53 0 96-43 96-96V320c0-17.7-14.3-32-32-32s-32 14.3-32 32v96c0 17.7-14.3 32-32 32H96c-17.7 0-32-14.3-32-32V160c0-17.7 14.3-32 32-32h96c17.7 0 32-14.3 32-32s-14.3-32-32-32H96z" />
                        </svg>
                    </button>
                </div>

                <p>Watermark</p>

            </div>
            <div style="width: 25%">
                <p> {{ userInfo?.credits }}
                    <svg xmlns="http://www.w3.org/2000/svg" width="16px" fill="#e9ad03" viewBox="0 0 512 512">
                        <path
                            d="M512 80c0 18-14.3 34.6-38.4 48c-29.1 16.1-72.5 27.5-122.3 30.9c-3.7-1.8-7.4-3.5-11.3-5C300.6 137.4 248.2 128 192 128c-8.3 0-16.4 .2-24.5 .6l-1.1-.6C142.3 114.6 128 98 128 80c0-44.2 86-80 192-80S512 35.8 512 80zM160.7 161.1c10.2-.7 20.7-1.1 31.3-1.1c62.2 0 117.4 12.3 152.5 31.4C369.3 204.9 384 221.7 384 240c0 4-.7 7.9-2.1 11.7c-4.6 13.2-17 25.3-35 35.5c0 0 0 0 0 0c-.1 .1-.3 .1-.4 .2l0 0 0 0c-.3 .2-.6 .3-.9 .5c-35 19.4-90.8 32-153.6 32c-59.6 0-112.9-11.3-148.2-29.1c-1.9-.9-3.7-1.9-5.5-2.9C14.3 274.6 0 258 0 240c0-34.8 53.4-64.5 128-75.4c10.5-1.5 21.4-2.7 32.7-3.5zM416 240c0-21.9-10.6-39.9-24.1-53.4c28.3-4.4 54.2-11.4 76.2-20.5c16.3-6.8 31.5-15.2 43.9-25.5V176c0 19.3-16.5 37.1-43.8 50.9c-14.6 7.4-32.4 13.7-52.4 18.5c.1-1.8 .2-3.5 .2-5.3zm-32 96c0 18-14.3 34.6-38.4 48c-1.8 1-3.6 1.9-5.5 2.9C304.9 404.7 251.6 416 192 416c-62.8 0-118.6-12.6-153.6-32C14.3 370.6 0 354 0 336V300.6c12.5 10.3 27.6 18.7 43.9 25.5C83.4 342.6 135.8 352 192 352s108.6-9.4 148.1-25.9c7.8-3.2 15.3-6.9 22.4-10.9c6.1-3.4 11.8-7.2 17.2-11.2c1.5-1.1 2.9-2.3 4.3-3.4V304v5.7V336zm32 0V304 278.1c19-4.2 36.5-9.5 52.1-16c16.3-6.8 31.5-15.2 43.9-25.5V272c0 10.5-5 21-14.9 30.9c-16.3 16.3-45 29.7-81.3 38.4c.1-1.7 .2-3.5 .2-5.3zM192 448c56.2 0 108.6-9.4 148.1-25.9c16.3-6.8 31.5-15.2 43.9-25.5V432c0 44.2-86 80-192 80S0 476.2 0 432V396.6c12.5 10.3 27.6 18.7 43.9 25.5C83.4 438.6 135.8 448 192 448z" />
                    </svg>
                </p>
                <p>Credits balance </p>
            </div>
        </div>
        <button v-if="userLoggedIn == $props.user" @click="deleteAccount" style="margin-top: 2vh;display: flex; align-items: center; cursor: pointer; background-color: #FF6A69; border-radius: 15px;
          padding: 10px; border: none ">Delete Account</button>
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


        <h1>{{ props.user }} don't have a profile</h1>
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


.watermarkInputDiv {
    width: 100%;
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: center;
}

.watermarkInputDiv input {
    margin-right: 5px;
    width: 50%;
    height: 100%;
}

.watermarkInputDiv button {
    width: 30%;
    max-height: 80%;
}
</style>

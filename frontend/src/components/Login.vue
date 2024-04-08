<script setup lang="ts">
import { api } from '@/http-api';
import { inject, ref } from 'vue';
import { useToast } from "vue-toastification";

// Un fix pour les erreurs de types d'en dessous
const { userLogged, updateUserLogged } = inject<{ userLogged: String; updateUserLogged: (user: String) => void }>('user-logged')!;
const { loggedIn, updateLoggedIn } = inject<{ loggedIn: boolean; updateLoggedIn: (user: boolean) => void }>('logged-in')!
const { sessionToken, updateSessionToken } = inject<{ sessionToken: String; updateSessionToken: (user: String) => void }>('session-token')!
const { creditsBalance, updateCreditsBalance, getCreditsBalance } = inject<{ creditsBalance: number; updateCreditsBalance: (user: number) => void; getCreditsBalance: () => void }>('credits-balance')!


const selectedMode = ref<String>('login');    // login ou register
const username = ref<String>('');
const password = ref<String>('');
const showPassword = ref<boolean>(false);
const toast = useToast();

function handleLogin() {
    if (username.value == '' || password.value == '') {
        toast.error("Please fill in both fields");
        return;
    }
    console.log(toast);
    console.log("in handle login");
    let userInput = username.value;
    // Envoyer la requête http
    api.login(username.value, password.value).then((e) => {
        // Si le login a réussi
        // stocker le sessionToken dans les cookies   
        // - set userLogged au bon username 
        // - set sessionToken au token que l'on a reçu
        // - set loggedIn à true
        console.log(e);

        localStorage.setItem('sessionToken', e.toString());
        updateSessionToken(e);
        updateUserLogged(userInput);
        updateLoggedIn(true);
        // va mettre à jour la balance de crédits
        getCreditsBalance();
        toast.success("Logged in, welcome " + userInput);
    })
        .catch((e) => {
            // Si le login a échoué: afficher message d'erreur
            toast.error(e.response.data);
            console.log(e);
        })
}
function handleRegister() {
    if (username.value == '' || password.value == '') {
        toast.error("Please fill in both fields");
        return;
    }
    api.register(username.value, password.value).then((e) => {
        switchSelectedMode();
        toast.success("Created your account, please log in now")
    })
        .catch((e) => {
            console.log(e);
        })
}
function logAsGuest() {
    updateUserLogged('Guest');
    updateSessionToken('');
    updateLoggedIn(true);
    toast.success("Logged as a guest")
}
function switchSelectedMode() {
    // On change la value de selectedMode, et on clear les input
    username.value = '';
    password.value = '';
    if (selectedMode.value == 'login') {
        selectedMode.value = 'register';
    }
    else {
        selectedMode.value = 'login';
    }
}


</script>

<template>
    <div class="container">
        <h1 v-if="selectedMode == 'login'">Login</h1>
        <h1 v-else>Register</h1>
        <p>Username</p>
        <input class="textInput" v-model="username">
        <p>Password</p>
        <div style="display: flex; flex-direction: row; width: 60%;">
            <div style="width: 90%">
                <input style="width: 100%" v-if="showPassword" type="text" v-model="password" />
                <input style="width: 100%" v-else type="password" v-model="password">
            </div>
            <button style="width: 10%; display: inline-block; align-items: center;"
                @click=" showPassword = !showPassword">
                <span v-if="showPassword"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 512">
                        <path
                            d="M38.8 5.1C28.4-3.1 13.3-1.2 5.1 9.2S-1.2 34.7 9.2 42.9l592 464c10.4 8.2 25.5 6.3 33.7-4.1s6.3-25.5-4.1-33.7L525.6 386.7c39.6-40.6 66.4-86.1 79.9-118.4c3.3-7.9 3.3-16.7 0-24.6c-14.9-35.7-46.2-87.7-93-131.1C465.5 68.8 400.8 32 320 32c-68.2 0-125 26.3-169.3 60.8L38.8 5.1zM223.1 149.5C248.6 126.2 282.7 112 320 112c79.5 0 144 64.5 144 144c0 24.9-6.3 48.3-17.4 68.7L408 294.5c8.4-19.3 10.6-41.4 4.8-63.3c-11.1-41.5-47.8-69.4-88.6-71.1c-5.8-.2-9.2 6.1-7.4 11.7c2.1 6.4 3.3 13.2 3.3 20.3c0 10.2-2.4 19.8-6.6 28.3l-90.3-70.8zM373 389.9c-16.4 6.5-34.3 10.1-53 10.1c-79.5 0-144-64.5-144-144c0-6.9 .5-13.6 1.4-20.2L83.1 161.5C60.3 191.2 44 220.8 34.5 243.7c-3.3 7.9-3.3 16.7 0 24.6c14.9 35.7 46.2 87.7 93 131.1C174.5 443.2 239.2 480 320 480c47.8 0 89.9-12.9 126.2-32.5L373 389.9z" />
                    </svg></span>
                <span v-else><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 576 512">
                        <path
                            d="M288 32c-80.8 0-145.5 36.8-192.6 80.6C48.6 156 17.3 208 2.5 243.7c-3.3 7.9-3.3 16.7 0 24.6C17.3 304 48.6 356 95.4 399.4C142.5 443.2 207.2 480 288 480s145.5-36.8 192.6-80.6c46.8-43.5 78.1-95.4 93-131.1c3.3-7.9 3.3-16.7 0-24.6c-14.9-35.7-46.2-87.7-93-131.1C433.5 68.8 368.8 32 288 32zM144 256a144 144 0 1 1 288 0 144 144 0 1 1 -288 0zm144-64c0 35.3-28.7 64-64 64c-7.1 0-13.9-1.2-20.3-3.3c-5.5-1.8-11.9 1.6-11.7 7.4c.3 6.9 1.3 13.8 3.2 20.7c13.7 51.2 66.4 81.6 117.6 67.9s81.6-66.4 67.9-117.6c-11.1-41.5-47.8-69.4-88.6-71.1c-5.8-.2-9.2 6.1-7.4 11.7c2.1 6.4 3.3 13.2 3.3 20.3z" />
                    </svg></span>
            </button>
        </div>

        <button v-if="selectedMode == 'login'" class="submitButton" @click="handleLogin">Login</button>
        <button v-else class="submitButton" @click="handleRegister">Register</button>
        <div v-if="selectedMode == 'login'"
            style="display: flex; align-items:center; justify-content: center; flex-direction: column; ">
            <p>You don't have an account ?</p>
            <p style="margin-top: 0"><span @click="logAsGuest" style="text-decoration: underline; cursor: pointer">Log
                    as a guest</span> or
                <span @click="switchSelectedMode" style="text-decoration: underline; cursor: pointer">register</span>
            </p>
        </div>
        <div v-else>
            <p>Already have an account ?</p>
            <p style="margin-top: 0">
                <span @click="switchSelectedMode" style="text-decoration: underline; cursor: pointer">Log in</span>
            </p>
        </div>
    </div>

</template>

<style scoped>
.container {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 30vw;

    background: rgba(255, 255, 255, 0.25);
    box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.37);
    backdrop-filter: blur(4px);
    -webkit-backdrop-filter: blur(4px);
    border-radius: 10px;
    border: 1px solid rgba(255, 255, 255, 0.18);
    color: black;
}

.submitButton {
    margin-top: 5vh;
    width: 30%;
    font-size: 150%;
    cursor: pointer;
    padding: 5px;
    border: none;
    border-radius: 15px;
    background-color: #219ebc;
    transition-duration: 0.3s;
}

.submitButton:hover {
    transform: scale(95%)
}

.submitButton:active {
    transform: scale(90%)
}

input {
    font-size: 150%;
}

.textInput {
    width: 60%;
}
</style>

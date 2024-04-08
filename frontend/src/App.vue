<script setup lang="ts">
import { ref } from 'vue';
import { provide } from 'vue'
import LoginComponent from './components/Login.vue'
import { api } from './http-api';
import { useToast } from "vue-toastification";
import router from "@/router";


const toast = useToast();

const loggedIn = ref<boolean>(false);
function updateLoggedIn(newValue: boolean) {
  loggedIn.value = newValue;
}


const userLoggedIn = ref<String>('');
function updateUserLogged(newValue: String) {
  userLoggedIn.value = newValue;
}
const sessionToken = ref<String>('');
function updateSessionToken(newValue: String) {
  sessionToken.value = newValue;
}

const creditsBalance = ref<number>(-1);
function updateCreditsBalance(newValue: number) {
  creditsBalance.value = newValue;
}
function getCreditsBalance() {
  api.getUserInfos(userLoggedIn.value)
    .then((data) => {
      console.log(data);
      updateCreditsBalance(data.credits);
    })
    .catch(e => {
      console.log(e);
    })
}
// On utilise la méthode provide, pour fournir ces valeurs à toutes les vues descendantes de App.vue (c'est à dire 
// toutes les vues de l'application). Cela évite de devoir passer les props tout le temps
provide('user-logged', { userLoggedIn, updateUserLogged });
provide('logged-in', { loggedIn, updateLoggedIn });
provide('session-token', { sessionToken, updateSessionToken });
provide('credits-balance', { creditsBalance, updateCreditsBalance, getCreditsBalance })

// On regarde dans le local storage si on a un token de session en cours, et si il est valide
function checkLocalStorageToken() {
  let currentToken = localStorage.getItem('sessionToken');
  if (currentToken == null) { return; }
  api.checkToken(currentToken).then((e) => {
    console.log(e);

    updateLoggedIn(true);
    updateUserLogged(e);
    updateSessionToken(String(currentToken));
    getCreditsBalance();
  })
    .catch((e) => {
      // Si le login a échoué: afficher message d'erreur
      console.log(e);
    })
}

checkLocalStorageToken();


function logOut() {
  localStorage.removeItem('sessionToken');
  updateLoggedIn(false);
  toast.info("Logged out, bye " + userLoggedIn.value)
}




</script>

<template>
  <div class="app">
    <nav>
      <ul>
        <li>
          <router-link to="/">Home</router-link>
        </li>
        <li>
          <router-link to="/upload">Upload</router-link>
        </li>
        <li>
          <router-link to="/carousel">Carousel</router-link>
        </li>
        <li>
          <router-link to="/gallery">Gallery</router-link>
        </li>
        <li>
          <router-link to="/users">Users</router-link>
        </li>

        <li v-if="loggedIn && userLoggedIn != 'Guest'"
          style="cursor: pointer; display: flex; flex-direction: column; align-items: center; justify-content: center; font-weight: bold; color: black"
          @click="router.push({ name: 'profile', params: { user: userLoggedIn.toString() } })" title="Go to profile">
          <span>{{ userLoggedIn }}</span>
          <span>{{ creditsBalance }}
            <svg xmlns="http://www.w3.org/2000/svg" width="16px" fill="#e9ad03" viewBox="0 0 512 512">
              <path
                d="M512 80c0 18-14.3 34.6-38.4 48c-29.1 16.1-72.5 27.5-122.3 30.9c-3.7-1.8-7.4-3.5-11.3-5C300.6 137.4 248.2 128 192 128c-8.3 0-16.4 .2-24.5 .6l-1.1-.6C142.3 114.6 128 98 128 80c0-44.2 86-80 192-80S512 35.8 512 80zM160.7 161.1c10.2-.7 20.7-1.1 31.3-1.1c62.2 0 117.4 12.3 152.5 31.4C369.3 204.9 384 221.7 384 240c0 4-.7 7.9-2.1 11.7c-4.6 13.2-17 25.3-35 35.5c0 0 0 0 0 0c-.1 .1-.3 .1-.4 .2l0 0 0 0c-.3 .2-.6 .3-.9 .5c-35 19.4-90.8 32-153.6 32c-59.6 0-112.9-11.3-148.2-29.1c-1.9-.9-3.7-1.9-5.5-2.9C14.3 274.6 0 258 0 240c0-34.8 53.4-64.5 128-75.4c10.5-1.5 21.4-2.7 32.7-3.5zM416 240c0-21.9-10.6-39.9-24.1-53.4c28.3-4.4 54.2-11.4 76.2-20.5c16.3-6.8 31.5-15.2 43.9-25.5V176c0 19.3-16.5 37.1-43.8 50.9c-14.6 7.4-32.4 13.7-52.4 18.5c.1-1.8 .2-3.5 .2-5.3zm-32 96c0 18-14.3 34.6-38.4 48c-1.8 1-3.6 1.9-5.5 2.9C304.9 404.7 251.6 416 192 416c-62.8 0-118.6-12.6-153.6-32C14.3 370.6 0 354 0 336V300.6c12.5 10.3 27.6 18.7 43.9 25.5C83.4 342.6 135.8 352 192 352s108.6-9.4 148.1-25.9c7.8-3.2 15.3-6.9 22.4-10.9c6.1-3.4 11.8-7.2 17.2-11.2c1.5-1.1 2.9-2.3 4.3-3.4V304v5.7V336zm32 0V304 278.1c19-4.2 36.5-9.5 52.1-16c16.3-6.8 31.5-15.2 43.9-25.5V272c0 10.5-5 21-14.9 30.9c-16.3 16.3-45 29.7-81.3 38.4c.1-1.7 .2-3.5 .2-5.3zM192 448c56.2 0 108.6-9.4 148.1-25.9c16.3-6.8 31.5-15.2 43.9-25.5V432c0 44.2-86 80-192 80S0 476.2 0 432V396.6c12.5 10.3 27.6 18.7 43.9 25.5C83.4 438.6 135.8 448 192 448z" />
            </svg></span>
        </li>
        <li v-if="loggedIn">
          <a style="display: flex; align-items: center; cursor: pointer; background-color: #FF6A69; border-radius: 15px; height: 2vh; max-height: 4vh;
          padding: 10px; " :title='" Click to logout"' @click="logOut"> Log out</a>
        </li>
      </ul>
    </nav>

    <div id="contentContainer">
      <div v-if="!loggedIn">
        <!-- La vue LoginComponent se charge de modifier les ref userLoggedIn et loggedIn -->
        <LoginComponent />
      </div>
      <router-view v-else />
    </div>
  </div>
</template>

<style>
body {
  background: rgb(238, 174, 202);
  background: radial-gradient(circle, rgba(238, 174, 202, 1) 0%, rgba(148, 187, 233, 1) 100%);
  margin: 0;
  padding: 0;
}

.app {
  text-align: center;
  font-family: Arial, Helvetica, sans-serif;
  color: #2c3e50;
  display: flex;
  flex-direction: column;
  align-items: center;
}

#contentContainer {
  display: flex;
  /* height: 90vh; */
  margin-top: 5vh;
  flex-direction: column;
  align-items: center;
  justify-content: start;
  margin-bottom: 2vh;
}



.app ul {
  list-style-type: none;
  margin: 0;
  padding: 0;
  margin-top: 1vh;
  width: 60vw;
  height: 5vh;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.37);

  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: space-around;
  /* Centrer les éléments de la liste horizontalement */
}



li a {
  display: block;
  color: black;
  font-weight: bold;
  font-size: 120%;
  text-align: center;
  padding: 14px 16px;
  text-decoration: none;
  transition-duration: 0.3s;
}

li a:hover {
  transform: scale(90%);
}

.error {
  color: red;
  font-weight: bold;
  list-style-type: none;
  margin-top: 1em;
}
</style>
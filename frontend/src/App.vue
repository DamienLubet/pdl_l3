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
          <router-link to="/">Users</router-link>
        </li>

        <li v-if="loggedIn && userLoggedIn != 'Guest'"
          style="cursor: pointer; display: flex; flex-direction: column; align-items: center; justify-content: center;"
          @click="router.push({ name: 'profile', params: { user: userLoggedIn.toString() } })" title="Go to profile">
          <span>{{ userLoggedIn }}</span>
          <span>{{ creditsBalance }} credits</span>
        </li>
        <li v-if="loggedIn">
          <button :title='"Click to logout"' @click="logOut"> Log out</button>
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
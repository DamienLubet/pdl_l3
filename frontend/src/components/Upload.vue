<script setup lang="ts">
import { inject, ref } from 'vue';
import { api } from '@/http-api';

const target = ref<HTMLInputElement>();
const returnCode = ref<string>("");

const { userLoggedIn, updateUserLogged } = inject<{ userLoggedIn: String; updateUserLogged: (user: String) => void }>('user-logged')!;
const { loggedIn, updateLoggedIn } = inject<{ loggedIn: boolean; updateLoggedIn: (user: boolean) => void }>('logged-in')!
const { creditsBalance, updateCreditsBalance, getCreditsBalance } = inject<{ creditsBalance: number; updateCreditsBalance: (user: number) => void; getCreditsBalance: () => void }>('credits-balance')!

const sessionToken: any = inject('session-token')
const sessionTokenValue: string = sessionToken.sessionToken._value;
function submitFile() {
  if (target.value !== null && target.value !== undefined && target.value.files !== null) {
    const file = target.value.files[0];
    if (file === undefined)
      return;
    let formData = new FormData();
    formData.append("file", file);
    // On met le token de session dans le formulaire, avec le fichier envoyé
    formData.append("token", sessionTokenValue)
    api.createImage(formData).then((e) => {
      if (target.value !== undefined)
        target.value.value = '';
      returnCode.value = e;
      getCreditsBalance();
    }).catch(e => {
      console.log(e);
      returnCode.value = "Cant upload image: " + e.response.statusText;
      // if (target.value !== undefined) {
      //   target.value = undefined;
      // }
    });
  }
}

function handleFileUpload(event: Event) {
  target.value = undefined;
  returnCode.value = "";
  target.value = (event.target as HTMLInputElement);
}

function logOut() {
  updateLoggedIn(false);
  updateUserLogged('');
}
</script>

<template>
  <div v-if="userLoggedIn != 'Guest'" class="container">
    <h1>Upload an image to the server</h1>
    <input style="display: none;" type="file" id="file" ref="file" @change="handleFileUpload" />

    <div style="width: 50%; display:flex; flex-direction: column; align-items: center; justify-content: space-between;">
      <button class="btnBrowse" onclick="document.getElementById('file').click();">Browse</button>

      <p style="color: #00b4d8;width: 45%;font-size: 120%;">{{ (target == undefined || target.files == undefined ||
    target.files.length == 0) ? '' : target.files[0].name }}</p>
      <!-- On n'affiche pas réellement l'input car c'est moche, on affiche plutôt un bouton qui redirige vers cette input lors du click -->

    </div>
    <p v-if='returnCode != ""'>{{ returnCode }}</p>
    <p></p>
    <div>
      <button class="submitButton" @click="submitFile">Submit</button>
    </div>
  </div>
  <div v-else class="container">
    <h1>You can't upload an image when logged as a guest</h1>
    <p @click="logOut" style="text-decoration: underline; cursor: pointer">Go back to login screen</p>
  </div>
</template>

<style scoped>
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-evenly;
  width: 30vw;
  height: 50vh;
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.37);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  color: black;
}

.submitButton {
  width: 25vw;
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

.btnBrowse {
  width: 45%;
  font-size: 120%;
  cursor: pointer;
  padding: 5px;
  border: none;
  border-radius: 10px;
}
</style>

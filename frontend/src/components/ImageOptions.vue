<script setup lang="ts">
import { defineProps, ref, inject, provide } from 'vue';
import { api } from '@/http-api';
import { ImageType } from '@/image';
import Image from './Image.vue';
import router from "@/router";
import { useToast } from 'vue-toastification';

const selectedChart = ref<string>('2D');
const inputNumber = ref<number>(1);
const imageSimilaireList = ref<ImageType[]>([]);
const imageData = ref<ImageType | null>(null);
const sessionToken: any = inject('session-token')
const sessionTokenValue: string = sessionToken.sessionToken._value;

const userLogged: any = inject('user-logged');
console.log(userLogged);
const userLoggedValue: string = userLogged.userLoggedIn._value;

const { creditsBalance, updateCreditsBalance, getCreditsBalance } = inject<{ creditsBalance: number; updateCreditsBalance: (user: number) => void; getCreditsBalance: () => void }>('credits-balance')!

const toast = useToast();





const props = defineProps<{ id: number }>()
console.log("getting id: " + props.id);
api.getImage(props.id, sessionTokenValue)
  .then((data: Blob) => {
    const reader = new window.FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
      const imgElt = document.getElementById("imgOptions-" + props.id);
      if (imgElt !== null && reader.result as string) {
        imgElt.setAttribute("src", (reader.result as string));
      }
    };
  })
  .catch(e => {
    console.log(e.message);
  });

api.getMetadata(props.id)
  .then((data: ImageType[]) => {
    console.log("Détails de l'image récupérés :", data);
    imageData.value = data[0]; // Accédez au premier élément du tableau
  })
  .catch(e => {
    console.log(e);
  });

const handleSubmit = () => {
  console.log('Type de graphique sélectionné :', selectedChart.value);
  console.log('Nombre saisi :', inputNumber.value);
  // Appeler votre API pour obtenir les images similaires en fonction des options sélectionnées
  // api.getSimilarImages(selectedChart.value, inputNumber.value).then((data) => { ... });
  api.getSimilar(props.id, inputNumber.value, selectedChart.value)
    .then((data) => {
      console.log("Détails de l'image récupérés :", data);
      imageSimilaireList.value = data;
      console.log("TTTTT");
      console.log(imageSimilaireList.value);


    })
    .catch(e => {
      console.log(e.message);
    });
};


const deleteImg = () => {
  console.log("Supprimer l'image avec l'ID:", props.id);
  console.log("Token :", sessionTokenValue);
  api.deleteImage(props.id, sessionTokenValue)
    .then(() => {
      const imgElt = document.getElementById("imgOptions-" + props.id);
      if (imgElt !== null) {
        imgElt.remove();
      }
      router.push('/');
    })
    .catch(e => {
      console.log(e.message);
    });
};

const unlockImage = () => {
  console.log("User logged = " + userLogged);
  if (userLogged == undefined || userLoggedValue == "Guest") {
    toast.error("You are not logged in");
    return;
  }
  if (imageData == null || imageData.value == null) {
    toast.error("Image data is still not loaded");
    return;
  }
  else if (userLoggedValue == imageData.value.owner) {
    toast.error("You can't unlock your own image");
    return;
  }
  api.unlockImage(props.id, sessionTokenValue)
    .then((data: Blob) => {
      getCreditsBalance();
      const reader = new window.FileReader();
      reader.readAsDataURL(data);
      reader.onload = () => {
        const imgElt = document.getElementById("imgOptions-" + props.id);
        if (imgElt !== null && reader.result as string) {
          imgElt.setAttribute("src", (reader.result as string));

        }
        toast.success("Unlocked image ! You can save it if you wish, it will be watermarked again if you refresh")
      };
    })
    .catch(e => {
      console.log(e.response);
      toast.error("Can't unlock image. Check your balance")
    })
}

const saveImage = () => {

  if (imageData.value && imageData.value.name) {
    const imgElt = document.getElementById("imgOptions-" + props.id);
    if (imgElt) {
      const imgSrc = imgElt.getAttribute("src");
      if (imgSrc) {
        const link = document.createElement('a');
        link.href = imgSrc;
        link.download = imageData.value.name; // Utilisez imageData.name pour obtenir le nom de l'image
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
      } else {
        console.error("Source de l'image non trouvée");
      }
    }
  } else {
    console.error("Les détails de l'image sont indisponibles");
  }
};

</script>

<template>
  <div class="container">
    <!-- image en gros -->
    <img style="width: 40vw; height: 20vw; border-radius: 10px; " :id="'imgOptions-' + id">
    <div class="imageContainer" style="margin-top: 2vh; background: rgba( 255, 255, 255, 0.25 )">

      <div style="width: 40vw; display:flex; flex-direction: row; justify-content: space-between; align-items: center">
        <div>
          <p>Image n° {{ props.id }}</p>
        </div>

        <div v-if="imageData != null" style="display: flex">
          <p style="margin-right: 1vw">Owner: {{ imageData!.owner }}</p>
          <p style="margin-right: 1vw">{{ imageData!.name }}</p>
          <p style="margin-right: 1vw">{{ imageData!.size }}</p>
          <p>{{ imageData!.weight }} KB</p>

        </div>
        <div style="display:flex">

          <svg v-if="imageData != null && userLoggedValue == imageData!.owner" @click="deleteImg"
            style="cursor: pointer; margin-right: 10px" width="24px" xmlns="http://www.w3.org/2000/svg"
            viewBox="0 0 448 512">
            <path
              d="M135.2 17.7L128 32H32C14.3 32 0 46.3 0 64S14.3 96 32 96H416c17.7 0 32-14.3 32-32s-14.3-32-32-32H320l-7.2-14.3C307.4 6.8 296.3 0 284.2 0H163.8c-12.1 0-23.2 6.8-28.6 17.7zM416 128H32L53.2 467c1.6 25.3 22.6 45 47.9 45H346.9c25.3 0 46.3-19.7 47.9-45L416 128z" />
          </svg>
          <svg v-else style="cursor: not-allowed; margin-right: 10px; opacity: 20%" width="24px"
            xmlns="http://www.w3.org/2000/svg" viewBox="0 0 448 512">
            <path
              d="M135.2 17.7L128 32H32C14.3 32 0 46.3 0 64S14.3 96 32 96H416c17.7 0 32-14.3 32-32s-14.3-32-32-32H320l-7.2-14.3C307.4 6.8 296.3 0 284.2 0H163.8c-12.1 0-23.2 6.8-28.6 17.7zM416 128H32L53.2 467c1.6 25.3 22.6 45 47.9 45H346.9c25.3 0 46.3-19.7 47.9-45L416 128z" />
          </svg>
          <svg @click="saveImage" style="cursor:pointer; margin-right: 10px" width="24px"
            xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512">
            <path
              d="M288 32c0-17.7-14.3-32-32-32s-32 14.3-32 32V274.7l-73.4-73.4c-12.5-12.5-32.8-12.5-45.3 0s-12.5 32.8 0 45.3l128 128c12.5 12.5 32.8 12.5 45.3 0l128-128c12.5-12.5 12.5-32.8 0-45.3s-32.8-12.5-45.3 0L288 274.7V32zM64 352c-35.3 0-64 28.7-64 64v32c0 35.3 28.7 64 64 64H448c35.3 0 64-28.7 64-64V416c0-35.3-28.7-64-64-64H346.5l-45.3 45.3c-25 25-65.5 25-90.5 0L165.5 352H64zm368 56a24 24 0 1 1 0 48 24 24 0 1 1 0-48z" />
          </svg>
          <svg v-if="imageData != null && userLoggedValue != imageData!.owner && userLoggedValue != 'Guest'"
            @click="unlockImage" title="Unlock image" style="cursor:pointer" width="24px"
            xmlns="http://www.w3.org/2000/svg" viewBox="0 0 448 512">
            <path
              d="M144 144c0-44.2 35.8-80 80-80c31.9 0 59.4 18.6 72.3 45.7c7.6 16 26.7 22.8 42.6 15.2s22.8-26.7 15.2-42.6C331 33.7 281.5 0 224 0C144.5 0 80 64.5 80 144v48H64c-35.3 0-64 28.7-64 64V448c0 35.3 28.7 64 64 64H384c35.3 0 64-28.7 64-64V256c0-35.3-28.7-64-64-64H144V144z" />
          </svg>
          <svg v-else style="cursor:not-allowed; opacity: 20%;" width="24px" xmlns="http://www.w3.org/2000/svg"
            viewBox="0 0 448 512">
            <path
              d="M144 144c0-44.2 35.8-80 80-80c31.9 0 59.4 18.6 72.3 45.7c7.6 16 26.7 22.8 42.6 15.2s22.8-26.7 15.2-42.6C331 33.7 281.5 0 224 0C144.5 0 80 64.5 80 144v48H64c-35.3 0-64 28.7-64 64V448c0 35.3 28.7 64 64 64H384c35.3 0 64-28.7 64-64V256c0-35.3-28.7-64-64-64H144V144z" />
          </svg>
        </div>
      </div>


    </div>


    <!-- Barre de sélection d'options -->
    <div class="imageContainer" style="margin-top: 1vh; background: rgba( 255, 200, 255, 0.25 )">

      <h1 style="font-size: 150%; text-align: center;">Images similaires :</h1>

      <div
        style="width: 40vw; height: 8vh; display:flex; flex-direction: row; justify-content: space-between; align-items: center">
        <div
          style="width:10vw ;display: flex; flex-direction: column; align-items: center; justify-content: center; height: 8vh; max-height: 8vh; min-height: 8vh">
          <label for="inputNumber" style="display: block;">Entrer un nombre :</label>
          <input
            style="background-color: transparent; border-radius: 5px; border: 1px solid white ; width: 5vw; text-align: center; font-size: 120%"
            type="number" v-model="inputNumber" id="inputNumber" min="0" max=imageList.length>
        </div>

        <div
          style="width:10vw ;display: flex; flex-direction: column; align-items: center; justify-content: center; height: 8vh; max-height: 8vh; min-height: 8vh">
          <p>Type d'histogramme</p>
          <div style="height: 5vh;width: 10vw; border: 1px solid white; border-radius: 10px">
            <button @click="selectedChart = '2D'"
              :style="{ fontSize: '100%', borderRadius: '10px', width: '50%', height: '100%', background: selectedChart === '2D' ? '#219ebc' : 'transparent', border: 'none' }">2D</button>
            <button @click="selectedChart = '3D'"
              :style="{ fontSize: '100%', borderRadius: '10px', width: '50%', height: '100%', background: selectedChart === '3D' ? '#219ebc' : 'transparent', border: 'none' }">3D</button>
          </div>
        </div>
        <div
          style="width:10vw ;display: flex; flex-direction: column; align-items: center; justify-content: center; height: 8vh; max-height: 8vh; min-height: 8vh">
          <svg width="2vw" fill="black" @click="handleSubmit" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512"
            style="cursor: pointer;">
            <path
              d="M416 208c0 45.9-14.9 88.3-40 122.7L502.6 457.4c12.5 12.5 12.5 32.8 0 45.3s-32.8 12.5-45.3 0L330.7 376c-34.4 25.2-76.8 40-122.7 40C93.1 416 0 322.9 0 208S93.1 0 208 0S416 93.1 416 208zM208 352a144 144 0 1 0 0-288 144 144 0 1 0 0 288z" />
          </svg>
        </div>
      </div>
    </div>

    <div class="afficher-Image">

      <figure class="imageContainer" :style="{ background: 'rgba( 255, 255, 255, 0.25 )' }"
        v-for=" image  in  imageSimilaireList " :key="image.id">
        <Image :id="image.id" />
        <figcaption>Score de similarité : {{ image.score }}</figcaption>
      </figure>
    </div>
  </div>







</template>

<style scoped>
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10px;
}

.imageContainer {
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  padding: 10px;
}


.afficher-Image {
  overflow-x: auto;
  overflow-y: hidden;
  margin-top: 3vh;
  width: 40vw;
  /* Plus, bien-sur, la largeur et hauteur du bloc que tu modifiera par la suite */
  height: 350px;
  display: flex;
  align-items: end;
}
</style>

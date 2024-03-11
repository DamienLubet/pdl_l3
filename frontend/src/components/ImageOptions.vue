<script setup lang="ts">
import { defineProps, ref } from 'vue';
import { api } from '@/http-api';
import { ImageType } from '@/image';
import Image from './Image.vue';

const selectedChart = ref<string>('histogram2D');
const inputNumber = ref<number>(0);
const imageSimilaireList = ref<ImageType[]>([]);

const props = defineProps<{ id: number }>()
console.log("getting id: " + props.id);
api.getImage(props.id)
.then((data: Blob) => {
    const reader = new window.FileReader();
    reader.readAsDataURL(data);
    reader.onload = () => {
        const imgElt = document.getElementById("imgOptions-" + props.id);
        if (imgElt !== null && reader.result as string) {
            console.log(reader.result)
            imgElt.setAttribute("src", (reader.result as string));
        }
    };
})
.catch(e => {
    console.log(e.message);
});

// // Calcul des paires d'images similaires
// const imagePairs = ref<ImageType[][]>([]);
// const updateImagePairs = () => {
//   const pairs: ImageType[][] = [];
//   for (let i = 0; i < imageList.value.length; i += 2) {
//     const pair: ImageType[] = [];
//     if (i < imageList.value.length) {
//       pair.push(imageList.value[i]);
//     }
//     if (i + 1 < imageList.value.length) {
//       pair.push(imageList.value[i + 1]);
//     }
//     pairs.push(pair);
//   }
//   imagePairs.value = pairs;
// };

// // Observer les changements dans la liste des images similaires
// watch(imageList, () => {
//   updateImagePairs();
// });

const handleSubmit = () => {
    console.log('Type de graphique sélectionné :', selectedChart.value);
    console.log('Nombre saisi :', inputNumber.value );
    // Appeler votre API pour obtenir les images similaires en fonction des options sélectionnées
    // api.getSimilarImages(selectedChart.value, inputNumber.value).then((data) => { ... });
    api.getSimilar(props.id, inputNumber.value, selectedChart.value)
    .then((data) => {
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
    api.deleteImage(props.id)
      .then(() => {
        const imgElt = document.getElementById("imgOptions-" + props.id);
        console.log("Element image trouvé:", imgElt);
        if (imgElt !== null) {
          imgElt.remove();
        }
      })
      .catch(e => {
        console.log(e.message);
      });
};

</script>

<template>
<div style="display: flex; flex-direction: column; align-items: center; justify-content: center">
<!-- image en gros -->
<img style="width: 40vw; height: 20vw; border-radius: 10px; " :id="'imgOptions-' + id">
<div style="width: 40vw; display:flex; flex-direction: row; justify-content: space-between; align-items: center">
<div>
<p style="color: white;">Image n° {{ props.id }}</p>
</div>
<div>
<button @click="deleteImg">Supprimer</button>
<button>Enregistrer</button>
</div>


</div>
<!-- bouton pour supprimer l'image -->
<!-- bouton pour enregistrer l'image -->
<!-- metadata de l'image -->

<!-- images similaires -->
<div class="flex-container">
    
    <!-- Barre de sélection d'options -->
    <div class="input-titre">
      <h1>Images similaires :</h1>
    </div>

    <form @submit.prevent="handleSubmit" class="form-example">
      <!-- Barre de sélection d'options -->
        <div class="input-graph">
          <label for="chartType">Choisir le type de graphique :</label>
          <select v-model="selectedChart" id="chartType">
            <option value="2D">2D</option>
            <option value="3D">3D</option>
          </select>
        </div>
      <!-- Barre pour saisir un nombre -->
        <div class="input-number">
          <label for="inputNumber">Entrer un nombre :</label>
          <input type="number" v-model="inputNumber" id="inputNumber" min="0" max=imageList.length>
        </div>
      <div class="submit">
        <input id="submitInput" type="submit" value="Search" style="display: none"/>
            <svg width="1vw" fill="red" onclick="document.getElementById('submitInput').click()" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512"><path d="M416 208c0 45.9-14.9 88.3-40 122.7L502.6 457.4c12.5 12.5 12.5 32.8 0 45.3s-32.8 12.5-45.3 0L330.7 376c-34.4 25.2-76.8 40-122.7 40C93.1 416 0 322.9 0 208S93.1 0 208 0S416 93.1 416 208zM208 352a144 144 0 1 0 0-288 144 144 0 1 0 0 288z"/></svg>
      </div>
    </form>
</div>
  

  <div class="afficher-Image">
        <Image v-for="image in imageSimilaireList" :id="image.id" :key="image.id" />
    </div>         
  </div>
    
    

</template>

<style scoped>
  .flex-container {
    display: flex;
    justify-content: space-between;
    inline-size: 1000px;
    position: relative;
  }

  .input-titre {
    font-family:Calibri (Body);
    letter-spacing:2px;
    font-size:14px;
    text-align:left;
  }
  
  .input-number {
    flex: 1;
    margin-right: 10px; /* Espace entre les deux groupes d'entrées */
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
  }
  
  .input-graph {
    flex: 1;
    /* margin-right: 10px; Espace entre les deux groupes d'entrées */
    
    position: absolute;
    top: 50%;
    left: 80%;
    transform: translate(-50%, -50%);
  }
  
  .afficher-Image {
    overflow-x: auto;
    overflow-y: hidden;
    width: 40vw; /* Plus, bien-sur, la largeur et hauteur du bloc que tu modifiera par la suite */
    height: 350px;
    display: flex;
    align-items: center;
  }
</style>

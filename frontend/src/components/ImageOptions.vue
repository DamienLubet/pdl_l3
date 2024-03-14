<script setup lang="ts">
import { defineProps, ref } from 'vue';
import { api } from '@/http-api';
import { ImageType } from '@/image';
import Image from './Image.vue';
import router from "@/router";

const selectedChart = ref<string>('histogram2D');
const inputNumber = ref<number>(0);
const imageSimilaireList = ref<ImageType[]>([]);
const image = ref<ImageType | null>(null);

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

const handleSubmit = () => {
    console.log('Type de graphique sélectionné :', selectedChart.value);
    console.log('Nombre saisi :', inputNumber.value );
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
    api.deleteImage(props.id)
      .then(() => {
        const imgElt = document.getElementById("imgOptions-" + props.id);
        console.log("Element image trouvé:", imgElt);
        if (imgElt !== null) {
          imgElt.remove();
        }
        router.push('/');
      })
      .catch(e => {
        console.log(e.message);
      });
};

const saveImage = () => {
  api.getMetadata(props.id)
    .then((data : ImageType[]) => {
      console.log("Détails de l'image récupérés :", data);
      const imageData = data[0]; // Accédez au premier élément du tableau
      if (imageData && imageData.name) {
        const imgElt = document.getElementById("imgOptions-" + props.id);
        if (imgElt) {
          const imgSrc = imgElt.getAttribute("src");
          if (imgSrc) {
            const link = document.createElement('a');
            link.href = imgSrc;
            link.download = imageData.name; // Utilisez imageData.name pour obtenir le nom de l'image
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
    })
    .catch(e => {
      console.log(e.message);
    });
};

</script>

<template>
<div style="height: 70vh; display: flex; flex-direction: column; align-items: center; justify-content: center">
<!-- image en gros -->
<img style="width: 40vw; height: 20vw; border-radius: 10px; " :id="'imgOptions-' + id">
<div style="width: 40vw; display:flex; flex-direction: row; justify-content: space-between; align-items: center">
<div>
<p style="color: white;">Image n° {{ props.id }}</p>
</div>
<div>
<button @click="deleteImg">Supprimer</button>
<button @click="saveImage">Enregistrer</button>
</div>


</div>
<!-- bouton pour supprimer l'image -->
<!-- bouton pour enregistrer l'image -->
<!-- metadata de l'image -->

<!-- images similaires -->
<div class="flex-container">
    
    <!-- Barre de sélection d'options -->
    <div class="input-titre">
      <h1 style="font-size: 12px; text-align: center;">Images similaires :</h1>
    </div>

    <!-- Barre pour saisir un nombre -->
    <div class="input-number">
      <label for="inputNumber" style="display: block;">Entrer un nombre :</label>
      <input type="number" v-model="inputNumber" id="inputNumber" min="0" max=imageList.length>
    </div> 
     
    <form @submit.prevent="handleSubmit" class="form-example">
      <!-- Barre de sélection d'options -->
      <div class="input-graph">
        <label for="chartType" style="margin-right: 10px;">Histogramme :</label>
        <div class="radio-buttons">
          <input type="radio" id="chartType2D" value="2D" v-model="selectedChart" checked>
          <label for="chartType2D">2D</label>
  
          <input type="radio" id="chartType3D" value="3D" v-model="selectedChart">
          <label for="chartType3D">3D</label>
        </div>
      </div>


      
      <!-- Barre pour rechercher -->  
      <div class="submit" style="margin-top: 10px;">
        <input id="submitInput" type="submit" value="Search" style="display: none;"/>
        <svg width="20" fill="red" onclick="document.getElementById('submitInput').click()" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" style="cursor: pointer;"><path d="M416 208c0 45.9-14.9 88.3-40 122.7L502.6 457.4c12.5 12.5 12.5 32.8 0 45.3s-32.8 12.5-45.3 0L330.7 376c-34.4 25.2-76.8 40-122.7 40C93.1 416 0 322.9 0 208S93.1 0 208 0S416 93.1 416 208zM208 352a144 144 0 1 0 0-288 144 144 0 1 0 0 288z"/></svg>
      </div>
    </form>
</div>  

<div class="afficher-Image">
    
    <figure v-for="image in imageSimilaireList"  :key="image.id">
      <figcaption></figcaption>
      <Image :id="image.id" />
      <figcaption>Score de similarité : {{ image.score }}</figcaption>
    </figure>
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
    font-family: Calibri (Body);
    letter-spacing: 2px;
    font-size: 14px;
    text-align: center;
  }
  
  .input-number {
    flex: 1;
    display: flex;
    align-items: center;
    margin-right: 10px; /* Espace entre les deux groupes d'entrées */
    position: absolute;
    top: 50%;
    left: 70%;
    transform: translate(-50%, -50%);
    width: 1000px;
  }

  .input-number label {
    margin-right: 10px;
  }
  
  .input-graph {
    flex: 1;
    display: flex;
    align-items: center;    
    margin-top: 10px;
    position: absolute;
    top: 50%;
    left: 70%;
    transform: translate(-50%, -50%);
  }

  .input-graph label {
  margin-right: 10px;
}

  .input-graph div {
  margin-top: 5px; /* Espace entre les boutons radio */
  }

  .radio-buttons {
    display: flex;
  }
  
  .radio-buttons input[type="radio"] {
    margin-right: 10px;
  }
  
  .submit {
    position: absolute;
    top: 50%;
    left: 90%;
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

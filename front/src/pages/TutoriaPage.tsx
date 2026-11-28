import ListaDePerguntas from "../components/ListaDePerguntas";
import PerguntaForm from "../components/PerguntaForm";
import useRespostasStream from "../hooks/useRespostasStream";
import usePerguntaStore from "../store/usePerguntaStore";

const TutoriaPage = () => {
  // Mantém o stream SSE aberto enquanto o usuário estiver nesta página
  useRespostasStream();
  const conectado = usePerguntaStore((s) => s.conectado);

  return (
    <>
      <h1 className="mb-1 text-xl font-semibold">
        Tutoria com IA
        <span className={"ms-3 text-sm font-normal " + (conectado ? "text-green-700" : "text-red-700")}>
          <i className={"bi me-1 " + (conectado ? "bi-wifi" : "bi-wifi-off")}></i>
          {conectado ? "conectado" : "desconectado"}
        </span>
      </h1>
      <hr className="mb-4" />

      <ListaDePerguntas />
      <PerguntaForm />
    </>
  )
}
export default TutoriaPage

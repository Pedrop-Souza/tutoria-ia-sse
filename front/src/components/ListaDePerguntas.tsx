import usePerguntaStore from "../store/usePerguntaStore";

const ListaDePerguntas = () => {
  const perguntas = usePerguntaStore((s) => s.perguntas);

  if (perguntas.length === 0) {
    return <p className="mb-4 text-gray-500">Nenhuma pergunta enviada ainda.</p>
  }

  return (
    <ul className="mb-4 space-y-3">
      {perguntas.map((pergunta) => (
        <li key={pergunta.correlationId} className="rounded-lg border border-gray-300 px-4 py-3">
          <p className="font-semibold">{pergunta.texto}</p>
          {pergunta.resposta === undefined ? (
            <p className="text-gray-500 italic">
              <i className="bi bi-hourglass-split me-1"></i>
              Aguardando resposta do tutor...
            </p>
          ) : (
            <p className={"whitespace-pre-wrap " + (pergunta.erro ? "text-red-700" : "text-gray-800")}>
              {pergunta.resposta}
            </p>
          )}
        </li>
      ))}
    </ul>
  )
}
export default ListaDePerguntas

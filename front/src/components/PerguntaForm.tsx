import { useForm } from "react-hook-form";
import z from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import useEnviarPergunta from "../hooks/useEnviarPergunta";
import type { PerguntaRequest } from "../interfaces/PerguntaRequest";

const schema = z.object({
  texto: z
    .string()
    .trim()
    .nonempty("Digite a sua pergunta.")
});

type PerguntaForm = z.infer<typeof schema>;

const PerguntaForm = () => {
  const {register, handleSubmit, reset, formState: {errors}} = useForm<PerguntaForm>({resolver: zodResolver(schema)});

  const {mutate: enviarPergunta,
         isPending: enviandoPergunta,
         error: errorEnviarPergunta} = useEnviarPergunta();

  const submit = ({texto}: PerguntaForm) => {
    const perguntaRequest: PerguntaRequest = {texto: texto};

    enviarPergunta(perguntaRequest, {
      onSuccess: () => {
        reset();
      }
    });
  };

  // O erro é exibido pela ErrorPage (errorElement do router)
  if (errorEnviarPergunta) throw errorEnviarPergunta;

  return (
    <form onSubmit={handleSubmit(submit)} className="mb-6" autoComplete="off">
      <div className="flex space-x-2">
        <input
          {...register("texto")}
          type="text"
          placeholder="Digite sua pergunta. Ex: O que é escopo?"
          className="w-full rounded-md border-2 border-gray-300 bg-white px-4 py-2 text-gray-900 outline-none hover:border-gray-500"
        />
        <button type="submit" disabled={enviandoPergunta} className="btn-success px-4 py-2">
          <i className="bi bi-send me-1"></i>
          Perguntar
        </button>
      </div>
      {errors.texto && <span className="text-red-700 text-sm font-semibold">{errors.texto.message}</span>}
    </form>
  )
}
export default PerguntaForm

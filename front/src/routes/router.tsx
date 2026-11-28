import { createBrowserRouter, Navigate } from "react-router-dom";
import Layout from "./Layout";
import LoginPage from "../pages/LoginPage";
import ErrorPage from "../pages/Errorpage";
import TutoriaPage from "../pages/TutoriaPage";
import PrivateRoutes from "./PrivateRoutes";

const router = createBrowserRouter([
    {
        path: "/",
        element: <Layout />,
        errorElement: <ErrorPage />,
        children: [
            // Quando o usuário acessa exatamente /, é redirecionado para /tutoria.
            {index: true, element: <Navigate to="/tutoria" replace />},
            {path: "login", element: <LoginPage />},
            {
                // Para perguntar ao tutor é preciso estar logado
                element: <PrivateRoutes />,
                children: [
                    {path: "tutoria", element: <TutoriaPage />},
                ]
            }
        ]
    }
])
export default router;

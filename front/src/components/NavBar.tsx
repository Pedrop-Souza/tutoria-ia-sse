import { NavLink } from "react-router-dom";
import "bootstrap-icons/font/bootstrap-icons.min.css";
import useTokenStore from "../store/TokenStore";

const NavBar = () => {
  const tokenResponse = useTokenStore((s) => s.tokenResponse);

  return (
    <nav className="mb-6 bg-gray-100 py-4">
      <div className="mx-3 md:mx-10 lg:mx-20">
        <div className="flex justify-between">
          <div className="flex items-center space-x-4">
            <NavLink className="text-gray-700 hover:text-black" to="/">
              <i className="bi bi-mortarboard me-1"></i>
              Tutoria
            </NavLink>
          </div>
          <div className="flex items-center space-x-4">
            {tokenResponse.idUsuario !== 0 && (
              <span className="text-gray-700">
                <i className="bi bi-person me-1"></i>
                {tokenResponse.nome}
              </span>
            )}
            <NavLink className="text-gray-700 hover:text-black" to="/login">
              {tokenResponse.idUsuario === 0 ?
              <>
                <i className="bi bi-box-arrow-in-right me-1"></i>
                Entrar
              </>
              :
              <>
                <i className="bi bi-box-arrow-left me-1"></i>
                Sair
              </>}
            </NavLink>
          </div>
        </div>
      </div>
    </nav>
  );
};
export default NavBar;

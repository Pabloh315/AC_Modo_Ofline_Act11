using CineApi.Data;
using CineApi.Models;
using Microsoft.EntityFrameworkCore;

namespace CineApi.Services
{
    public class LoginService
    {
        private readonly CineContext _context;

        public LoginService(CineContext context)
        {
            _context = context;
        }

        public async Task<LoginResponse?> LoginAsync(string usuario, string contrasena)
    {
        var user = await _context.Usuarios
            .Include(u => u.Rol)
            .FirstOrDefaultAsync(u => u.Usuario == usuario && u.Contrasena == contrasena);

        if (user == null)
            return null;

        return new LoginResponse
        {
            Id = user.Id,
                    Usuario = user.Usuario,
                    Rol = user.Rol.Nombre
        };
    }
    }
}

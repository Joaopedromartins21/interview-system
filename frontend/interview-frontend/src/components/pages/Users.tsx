import React, { useState } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Plus, Edit, Trash2, UserCheck, UserX } from 'lucide-react';
import { useApi } from '@/hooks/useApi';
import apiService from '@/services/api';
import { User, UserRole } from '@/types';

const Users: React.FC = () => {
  const { data: users, loading, refetch } = useApi(() => apiService.getUsers());
  const [selectedRole, setSelectedRole] = useState<'ALL' | UserRole>('ALL');

  const filteredUsers = users?.filter(user => 
    selectedRole === 'ALL' || user.role === selectedRole
  ) || [];

  const getRoleBadge = (role: UserRole) => {
    const roleConfig = {
      [UserRole.CANDIDATE]: { label: 'Candidato', className: 'bg-blue-100 text-blue-800' },
      [UserRole.INTERVIEWER]: { label: 'Entrevistador', className: 'bg-green-100 text-green-800' },
      [UserRole.ADMIN]: { label: 'Admin', className: 'bg-purple-100 text-purple-800' }
    };
    
    const config = roleConfig[role];
    return (
      <Badge className={config.className}>
        {config.label}
      </Badge>
    );
  };

  const getStatusBadge = (active: boolean) => {
    return (
      <Badge className={active ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}>
        {active ? 'Ativo' : 'Inativo'}
      </Badge>
    );
  };

  const handleDeactivateUser = async (id: number) => {
    try {
      await apiService.deactivateUser(id);
      refetch();
    } catch (error) {
      console.error('Erro ao desativar usuário:', error);
    }
  };

  const handleDeleteUser = async (id: number) => {
    if (window.confirm('Tem certeza que deseja excluir este usuário?')) {
      try {
        await apiService.deleteUser(id);
        refetch();
      } catch (error) {
        console.error('Erro ao excluir usuário:', error);
      }
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Usuários</h1>
          <p className="text-gray-600 mt-2">
            Gerencie candidatos, entrevistadores e administradores
          </p>
        </div>
        <Button className="bg-blue-600 hover:bg-blue-700">
          <Plus className="mr-2 h-4 w-4" />
          Novo Usuário
        </Button>
      </div>

      {/* Filters */}
      <Card>
        <CardContent className="p-6">
          <div className="flex flex-wrap gap-2">
            <Button
              variant={selectedRole === 'ALL' ? 'default' : 'outline'}
              onClick={() => setSelectedRole('ALL')}
              size="sm"
            >
              Todos
            </Button>
            <Button
              variant={selectedRole === UserRole.CANDIDATE ? 'default' : 'outline'}
              onClick={() => setSelectedRole(UserRole.CANDIDATE)}
              size="sm"
            >
              Candidatos
            </Button>
            <Button
              variant={selectedRole === UserRole.INTERVIEWER ? 'default' : 'outline'}
              onClick={() => setSelectedRole(UserRole.INTERVIEWER)}
              size="sm"
            >
              Entrevistadores
            </Button>
            <Button
              variant={selectedRole === UserRole.ADMIN ? 'default' : 'outline'}
              onClick={() => setSelectedRole(UserRole.ADMIN)}
              size="sm"
            >
              Administradores
            </Button>
          </div>
        </CardContent>
      </Card>

      {/* Users Table */}
      <Card>
        <CardHeader>
          <CardTitle>
            Lista de Usuários ({filteredUsers.length})
          </CardTitle>
        </CardHeader>
        <CardContent>
          {loading ? (
            <div className="text-center py-8">
              <p className="text-gray-500">Carregando usuários...</p>
            </div>
          ) : filteredUsers.length === 0 ? (
            <div className="text-center py-8">
              <p className="text-gray-500">Nenhum usuário encontrado</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left p-4 font-medium text-gray-900">Nome</th>
                    <th className="text-left p-4 font-medium text-gray-900">Email</th>
                    <th className="text-left p-4 font-medium text-gray-900">Função</th>
                    <th className="text-left p-4 font-medium text-gray-900">Status</th>
                    <th className="text-left p-4 font-medium text-gray-900">Criado em</th>
                    <th className="text-left p-4 font-medium text-gray-900">Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredUsers.map((user) => (
                    <tr key={user.id} className="border-b hover:bg-gray-50">
                      <td className="p-4">
                        <div>
                          <p className="font-medium text-gray-900">{user.name}</p>
                        </div>
                      </td>
                      <td className="p-4">
                        <p className="text-gray-600">{user.email}</p>
                      </td>
                      <td className="p-4">
                        {getRoleBadge(user.role)}
                      </td>
                      <td className="p-4">
                        {getStatusBadge(user.active)}
                      </td>
                      <td className="p-4">
                        <p className="text-gray-600">
                          {new Date(user.createdAt).toLocaleDateString('pt-BR')}
                        </p>
                      </td>
                      <td className="p-4">
                        <div className="flex space-x-2">
                          <Button
                            variant="outline"
                            size="sm"
                            className="text-blue-600 hover:text-blue-700"
                          >
                            <Edit className="h-4 w-4" />
                          </Button>
                          {user.active ? (
                            <Button
                              variant="outline"
                              size="sm"
                              className="text-yellow-600 hover:text-yellow-700"
                              onClick={() => handleDeactivateUser(user.id)}
                            >
                              <UserX className="h-4 w-4" />
                            </Button>
                          ) : (
                            <Button
                              variant="outline"
                              size="sm"
                              className="text-green-600 hover:text-green-700"
                            >
                              <UserCheck className="h-4 w-4" />
                            </Button>
                          )}
                          <Button
                            variant="outline"
                            size="sm"
                            className="text-red-600 hover:text-red-700"
                            onClick={() => handleDeleteUser(user.id)}
                          >
                            <Trash2 className="h-4 w-4" />
                          </Button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
};

export default Users;


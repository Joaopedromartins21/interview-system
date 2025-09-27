import React from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';
import { TrendingUp, Users, Calendar, Award, Target } from 'lucide-react';
import { useApi } from '@/hooks/useApi';
import apiService from '@/services/api';

const Stats: React.FC = () => {
  const { data: userStats, loading: userStatsLoading } = useApi(() => apiService.getUserStats());
  const { data: interviewStats, loading: interviewStatsLoading } = useApi(() => apiService.getInterviewStats());

  // Dados para gráfico de usuários por role
  const userRoleData = userStats ? [
    { name: 'Candidatos', value: userStats.candidates, color: '#3B82F6' },
    { name: 'Entrevistadores', value: userStats.interviewers, color: '#10B981' },
    { name: 'Administradores', value: userStats.admins, color: '#8B5CF6' }
  ] : [];

  // Dados para gráfico de status das entrevistas
  const interviewStatusData = interviewStats ? [
    { name: 'Agendadas', value: interviewStats.scheduled, color: '#3B82F6' },
    { name: 'Em Andamento', value: interviewStats.inProgress, color: '#F59E0B' },
    { name: 'Concluídas', value: interviewStats.completed, color: '#10B981' },
    { name: 'Canceladas', value: interviewStats.cancelled, color: '#EF4444' }
  ] : [];

  // Dados simulados para gráfico de entrevistas por mês
  const monthlyData = [
    { month: 'Jan', interviews: 12, completed: 10 },
    { month: 'Fev', interviews: 15, completed: 13 },
    { month: 'Mar', interviews: 18, completed: 16 },
    { month: 'Abr', interviews: 22, completed: 19 },
    { month: 'Mai', interviews: 25, completed: 22 },
    { month: 'Jun', interviews: 20, completed: 18 }
  ];

  const COLORS = ['#3B82F6', '#10B981', '#8B5CF6', '#F59E0B', '#EF4444'];

  const renderCustomizedLabel = ({ cx, cy, midAngle, innerRadius, outerRadius, percent }: any) => {
    if (percent < 0.05) return null; // Não mostrar labels para fatias muito pequenas
    
    const RADIAN = Math.PI / 180;
    const radius = innerRadius + (outerRadius - innerRadius) * 0.5;
    const x = cx + radius * Math.cos(-midAngle * RADIAN);
    const y = cy + radius * Math.sin(-midAngle * RADIAN);

    return (
      <text 
        x={x} 
        y={y} 
        fill="white" 
        textAnchor={x > cx ? 'start' : 'end'} 
        dominantBaseline="central"
        fontSize="12"
        fontWeight="bold"
      >
        {`${(percent * 100).toFixed(0)}%`}
      </text>
    );
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Estatísticas</h1>
        <p className="text-gray-600 mt-2">
          Análise detalhada do desempenho do sistema
        </p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <Card>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Total de Usuários</p>
                <p className="text-2xl font-bold text-gray-900">
                  {userStatsLoading ? '...' : userStats?.total || 0}
                </p>
              </div>
              <div className="p-3 rounded-full bg-blue-100">
                <Users className="h-6 w-6 text-blue-600" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Total de Entrevistas</p>
                <p className="text-2xl font-bold text-gray-900">
                  {interviewStatsLoading ? '...' : interviewStats?.total || 0}
                </p>
              </div>
              <div className="p-3 rounded-full bg-green-100">
                <Calendar className="h-6 w-6 text-green-600" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Taxa de Conclusão</p>
                <p className="text-2xl font-bold text-gray-900">
                  {interviewStatsLoading ? '...' : 
                    interviewStats?.total ? 
                      `${Math.round((interviewStats.completed / interviewStats.total) * 100)}%` : 
                      '0%'
                  }
                </p>
              </div>
              <div className="p-3 rounded-full bg-purple-100">
                <Target className="h-6 w-6 text-purple-600" />
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Score Médio</p>
                <p className="text-2xl font-bold text-gray-900">
                  {interviewStatsLoading ? '...' : 
                    interviewStats?.averageScore ? 
                      `${interviewStats.averageScore.toFixed(1)}%` : 
                      'N/A'
                  }
                </p>
              </div>
              <div className="p-3 rounded-full bg-yellow-100">
                <Award className="h-6 w-6 text-yellow-600" />
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Gráfico de Usuários por Role */}
        <Card>
          <CardHeader>
            <CardTitle>Distribuição de Usuários</CardTitle>
          </CardHeader>
          <CardContent>
            {userStatsLoading ? (
              <div className="h-64 flex items-center justify-center">
                <p className="text-gray-500">Carregando...</p>
              </div>
            ) : (
              <ResponsiveContainer width="100%" height={300}>
                <PieChart>
                  <Pie
                    data={userRoleData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={renderCustomizedLabel}
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {userRoleData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            )}
          </CardContent>
        </Card>

        {/* Gráfico de Status das Entrevistas */}
        <Card>
          <CardHeader>
            <CardTitle>Status das Entrevistas</CardTitle>
          </CardHeader>
          <CardContent>
            {interviewStatsLoading ? (
              <div className="h-64 flex items-center justify-center">
                <p className="text-gray-500">Carregando...</p>
              </div>
            ) : (
              <ResponsiveContainer width="100%" height={300}>
                <PieChart>
                  <Pie
                    data={interviewStatusData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={renderCustomizedLabel}
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {interviewStatusData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            )}
          </CardContent>
        </Card>
      </div>

      {/* Gráfico de Entrevistas por Mês */}
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center">
            <TrendingUp className="mr-2 h-5 w-5" />
            Entrevistas por Mês
          </CardTitle>
        </CardHeader>
        <CardContent>
          <ResponsiveContainer width="100%" height={400}>
            <BarChart data={monthlyData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="month" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="interviews" fill="#3B82F6" name="Total" />
              <Bar dataKey="completed" fill="#10B981" name="Concluídas" />
            </BarChart>
          </ResponsiveContainer>
        </CardContent>
      </Card>

      {/* Resumo Detalhado */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <Card>
          <CardHeader>
            <CardTitle>Resumo de Usuários</CardTitle>
          </CardHeader>
          <CardContent>
            {userStatsLoading ? (
              <p className="text-gray-500">Carregando...</p>
            ) : userStats ? (
              <div className="space-y-4">
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Candidatos:</span>
                  <span className="font-semibold">{userStats.candidates}</span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Entrevistadores:</span>
                  <span className="font-semibold">{userStats.interviewers}</span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Administradores:</span>
                  <span className="font-semibold">{userStats.admins}</span>
                </div>
                <div className="border-t pt-4">
                  <div className="flex justify-between items-center">
                    <span className="text-gray-900 font-medium">Total:</span>
                    <span className="font-bold text-lg">{userStats.total}</span>
                  </div>
                </div>
              </div>
            ) : (
              <p className="text-gray-500">Dados não disponíveis</p>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Resumo de Entrevistas</CardTitle>
          </CardHeader>
          <CardContent>
            {interviewStatsLoading ? (
              <p className="text-gray-500">Carregando...</p>
            ) : interviewStats ? (
              <div className="space-y-4">
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Agendadas:</span>
                  <span className="font-semibold">{interviewStats.scheduled}</span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Em Andamento:</span>
                  <span className="font-semibold">{interviewStats.inProgress}</span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Concluídas:</span>
                  <span className="font-semibold">{interviewStats.completed}</span>
                </div>
                <div className="flex justify-between items-center">
                  <span className="text-gray-600">Canceladas:</span>
                  <span className="font-semibold">{interviewStats.cancelled}</span>
                </div>
                <div className="border-t pt-4">
                  <div className="flex justify-between items-center">
                    <span className="text-gray-900 font-medium">Total:</span>
                    <span className="font-bold text-lg">{interviewStats.total}</span>
                  </div>
                  {interviewStats.averageScore && (
                    <div className="flex justify-between items-center mt-2">
                      <span className="text-gray-900 font-medium">Score Médio:</span>
                      <span className="font-bold text-lg">{interviewStats.averageScore.toFixed(1)}%</span>
                    </div>
                  )}
                </div>
              </div>
            ) : (
              <p className="text-gray-500">Dados não disponíveis</p>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
};

export default Stats;


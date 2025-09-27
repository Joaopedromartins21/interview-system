import React from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Users, Calendar, CheckCircle, Clock, TrendingUp } from 'lucide-react';
import { useApi } from '@/hooks/useApi';
import apiService from '@/services/api';

const Dashboard: React.FC = () => {
  const { data: userStats, loading: userStatsLoading } = useApi(() => apiService.getUserStats());
  const { data: interviewStats, loading: interviewStatsLoading } = useApi(() => apiService.getInterviewStats());
  const { data: upcomingInterviews, loading: upcomingLoading } = useApi(() => apiService.getUpcomingInterviews());
  const { data: todayInterviews, loading: todayLoading } = useApi(() => apiService.getTodayInterviews());

  const statsCards = [
    {
      title: 'Total de Usuários',
      value: userStats?.total || 0,
      icon: Users,
      color: 'text-blue-600',
      bgColor: 'bg-blue-100',
      loading: userStatsLoading
    },
    {
      title: 'Entrevistas Agendadas',
      value: interviewStats?.scheduled || 0,
      icon: Calendar,
      color: 'text-yellow-600',
      bgColor: 'bg-yellow-100',
      loading: interviewStatsLoading
    },
    {
      title: 'Entrevistas Concluídas',
      value: interviewStats?.completed || 0,
      icon: CheckCircle,
      color: 'text-green-600',
      bgColor: 'bg-green-100',
      loading: interviewStatsLoading
    },
    {
      title: 'Score Médio',
      value: interviewStats?.averageScore ? `${interviewStats.averageScore.toFixed(1)}%` : 'N/A',
      icon: TrendingUp,
      color: 'text-purple-600',
      bgColor: 'bg-purple-100',
      loading: interviewStatsLoading
    }
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Dashboard</h1>
        <p className="text-gray-600 mt-2">
          Visão geral do sistema de entrevistas
        </p>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {statsCards.map((stat, index) => {
          const Icon = stat.icon;
          return (
            <Card key={index}>
              <CardContent className="p-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-medium text-gray-600">
                      {stat.title}
                    </p>
                    <p className="text-2xl font-bold text-gray-900">
                      {stat.loading ? '...' : stat.value}
                    </p>
                  </div>
                  <div className={`p-3 rounded-full ${stat.bgColor}`}>
                    <Icon className={`h-6 w-6 ${stat.color}`} />
                  </div>
                </div>
              </CardContent>
            </Card>
          );
        })}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Entrevistas de Hoje */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center">
              <Clock className="mr-2 h-5 w-5" />
              Entrevistas de Hoje
            </CardTitle>
          </CardHeader>
          <CardContent>
            {todayLoading ? (
              <p className="text-gray-500">Carregando...</p>
            ) : todayInterviews && todayInterviews.length > 0 ? (
              <div className="space-y-3">
                {todayInterviews.slice(0, 5).map((interview) => (
                  <div key={interview.id} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                    <div>
                      <p className="font-medium text-gray-900">{interview.title}</p>
                      <p className="text-sm text-gray-600">
                        {new Date(interview.scheduledDate).toLocaleTimeString('pt-BR', {
                          hour: '2-digit',
                          minute: '2-digit'
                        })}
                      </p>
                    </div>
                    <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                      interview.status === 'SCHEDULED' 
                        ? 'bg-blue-100 text-blue-800'
                        : interview.status === 'IN_PROGRESS'
                        ? 'bg-yellow-100 text-yellow-800'
                        : 'bg-green-100 text-green-800'
                    }`}>
                      {interview.status === 'SCHEDULED' && 'Agendada'}
                      {interview.status === 'IN_PROGRESS' && 'Em Andamento'}
                      {interview.status === 'COMPLETED' && 'Concluída'}
                    </span>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-gray-500">Nenhuma entrevista agendada para hoje</p>
            )}
          </CardContent>
        </Card>

        {/* Próximas Entrevistas */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center">
              <Calendar className="mr-2 h-5 w-5" />
              Próximas Entrevistas
            </CardTitle>
          </CardHeader>
          <CardContent>
            {upcomingLoading ? (
              <p className="text-gray-500">Carregando...</p>
            ) : upcomingInterviews && upcomingInterviews.length > 0 ? (
              <div className="space-y-3">
                {upcomingInterviews.slice(0, 5).map((interview) => (
                  <div key={interview.id} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                    <div>
                      <p className="font-medium text-gray-900">{interview.title}</p>
                      <p className="text-sm text-gray-600">
                        {new Date(interview.scheduledDate).toLocaleDateString('pt-BR')} às{' '}
                        {new Date(interview.scheduledDate).toLocaleTimeString('pt-BR', {
                          hour: '2-digit',
                          minute: '2-digit'
                        })}
                      </p>
                    </div>
                    <span className="px-2 py-1 text-xs font-medium rounded-full bg-blue-100 text-blue-800">
                      Agendada
                    </span>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-gray-500">Nenhuma entrevista próxima</p>
            )}
          </CardContent>
        </Card>
      </div>

      {/* Quick Actions */}
      <Card>
        <CardHeader>
          <CardTitle>Ações Rápidas</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex flex-wrap gap-4">
            <Button className="bg-blue-600 hover:bg-blue-700">
              <Users className="mr-2 h-4 w-4" />
              Novo Usuário
            </Button>
            <Button className="bg-green-600 hover:bg-green-700">
              <Calendar className="mr-2 h-4 w-4" />
              Nova Entrevista
            </Button>
            <Button variant="outline">
              <TrendingUp className="mr-2 h-4 w-4" />
              Ver Relatórios
            </Button>
          </div>
        </CardContent>
      </Card>
    </div>
  );
};

export default Dashboard;


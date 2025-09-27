import React, { useState } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Plus, Edit, Trash2, MessageSquare, Star } from 'lucide-react';
import { useApi } from '@/hooks/useApi';
import apiService from '@/services/api';
import { Interview, InterviewStatus } from '@/types';

const Interviews: React.FC = () => {
  const { data: interviews, loading, refetch } = useApi(() => apiService.getInterviews());
  const [selectedStatus, setSelectedStatus] = useState<'ALL' | InterviewStatus>('ALL');

  const filteredInterviews = interviews?.filter(interview => 
    selectedStatus === 'ALL' || interview.status === selectedStatus
  ) || [];

  const getStatusBadge = (status: InterviewStatus) => {
    const statusConfig = {
      [InterviewStatus.SCHEDULED]: { label: 'Agendada', className: 'bg-blue-100 text-blue-800' },
      [InterviewStatus.IN_PROGRESS]: { label: 'Em Andamento', className: 'bg-yellow-100 text-yellow-800' },
      [InterviewStatus.COMPLETED]: { label: 'Concluída', className: 'bg-green-100 text-green-800' },
      [InterviewStatus.CANCELLED]: { label: 'Cancelada', className: 'bg-red-100 text-red-800' },
      [InterviewStatus.RESCHEDULED]: { label: 'Reagendada', className: 'bg-purple-100 text-purple-800' }
    };
    
    const config = statusConfig[status];
    return (
      <Badge className={config.className}>
        {config.label}
      </Badge>
    );
  };

  const getScoreBadge = (score?: number) => {
    if (!score) return null;
    
    let className = 'bg-gray-100 text-gray-800';
    if (score >= 80) className = 'bg-green-100 text-green-800';
    else if (score >= 60) className = 'bg-yellow-100 text-yellow-800';
    else if (score >= 40) className = 'bg-orange-100 text-orange-800';
    else className = 'bg-red-100 text-red-800';
    
    return (
      <Badge className={className}>
        {score}%
      </Badge>
    );
  };

  const handleDeleteInterview = async (id: number) => {
    if (window.confirm('Tem certeza que deseja excluir esta entrevista?')) {
      try {
        await apiService.deleteInterview(id);
        refetch();
      } catch (error) {
        console.error('Erro ao excluir entrevista:', error);
      }
    }
  };

  const handleUpdateStatus = async (id: number, status: InterviewStatus) => {
    try {
      await apiService.updateInterviewStatus(id, status);
      refetch();
    } catch (error) {
      console.error('Erro ao atualizar status:', error);
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Entrevistas</h1>
          <p className="text-gray-600 mt-2">
            Gerencie todas as entrevistas do sistema
          </p>
        </div>
        <Button className="bg-green-600 hover:bg-green-700">
          <Plus className="mr-2 h-4 w-4" />
          Nova Entrevista
        </Button>
      </div>

      {/* Filters */}
      <Card>
        <CardContent className="p-6">
          <div className="flex flex-wrap gap-2">
            <Button
              variant={selectedStatus === 'ALL' ? 'default' : 'outline'}
              onClick={() => setSelectedStatus('ALL')}
              size="sm"
            >
              Todas
            </Button>
            <Button
              variant={selectedStatus === InterviewStatus.SCHEDULED ? 'default' : 'outline'}
              onClick={() => setSelectedStatus(InterviewStatus.SCHEDULED)}
              size="sm"
            >
              Agendadas
            </Button>
            <Button
              variant={selectedStatus === InterviewStatus.IN_PROGRESS ? 'default' : 'outline'}
              onClick={() => setSelectedStatus(InterviewStatus.IN_PROGRESS)}
              size="sm"
            >
              Em Andamento
            </Button>
            <Button
              variant={selectedStatus === InterviewStatus.COMPLETED ? 'default' : 'outline'}
              onClick={() => setSelectedStatus(InterviewStatus.COMPLETED)}
              size="sm"
            >
              Concluídas
            </Button>
            <Button
              variant={selectedStatus === InterviewStatus.CANCELLED ? 'default' : 'outline'}
              onClick={() => setSelectedStatus(InterviewStatus.CANCELLED)}
              size="sm"
            >
              Canceladas
            </Button>
          </div>
        </CardContent>
      </Card>

      {/* Interviews Table */}
      <Card>
        <CardHeader>
          <CardTitle>
            Lista de Entrevistas ({filteredInterviews.length})
          </CardTitle>
        </CardHeader>
        <CardContent>
          {loading ? (
            <div className="text-center py-8">
              <p className="text-gray-500">Carregando entrevistas...</p>
            </div>
          ) : filteredInterviews.length === 0 ? (
            <div className="text-center py-8">
              <p className="text-gray-500">Nenhuma entrevista encontrada</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left p-4 font-medium text-gray-900">Título</th>
                    <th className="text-left p-4 font-medium text-gray-900">Data/Hora</th>
                    <th className="text-left p-4 font-medium text-gray-900">Status</th>
                    <th className="text-left p-4 font-medium text-gray-900">Score</th>
                    <th className="text-left p-4 font-medium text-gray-900">Candidato</th>
                    <th className="text-left p-4 font-medium text-gray-900">Entrevistador</th>
                    <th className="text-left p-4 font-medium text-gray-900">Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredInterviews.map((interview) => (
                    <tr key={interview.id} className="border-b hover:bg-gray-50">
                      <td className="p-4">
                        <div>
                          <p className="font-medium text-gray-900">{interview.title}</p>
                          {interview.description && (
                            <p className="text-sm text-gray-600 mt-1">
                              {interview.description.length > 50 
                                ? `${interview.description.substring(0, 50)}...`
                                : interview.description
                              }
                            </p>
                          )}
                        </div>
                      </td>
                      <td className="p-4">
                        <div>
                          <p className="text-gray-900">
                            {new Date(interview.scheduledDate).toLocaleDateString('pt-BR')}
                          </p>
                          <p className="text-sm text-gray-600">
                            {new Date(interview.scheduledDate).toLocaleTimeString('pt-BR', {
                              hour: '2-digit',
                              minute: '2-digit'
                            })}
                          </p>
                        </div>
                      </td>
                      <td className="p-4">
                        {getStatusBadge(interview.status)}
                      </td>
                      <td className="p-4">
                        {interview.score ? getScoreBadge(interview.score) : (
                          <span className="text-gray-400">-</span>
                        )}
                      </td>
                      <td className="p-4">
                        <p className="text-gray-600">ID: {interview.candidateId}</p>
                      </td>
                      <td className="p-4">
                        <p className="text-gray-600">ID: {interview.interviewerId}</p>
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
                          {interview.status === InterviewStatus.COMPLETED && interview.feedback && (
                            <Button
                              variant="outline"
                              size="sm"
                              className="text-green-600 hover:text-green-700"
                              title="Ver feedback"
                            >
                              <MessageSquare className="h-4 w-4" />
                            </Button>
                          )}
                          {interview.status === InterviewStatus.SCHEDULED && (
                            <Button
                              variant="outline"
                              size="sm"
                              className="text-yellow-600 hover:text-yellow-700"
                              onClick={() => handleUpdateStatus(interview.id, InterviewStatus.IN_PROGRESS)}
                              title="Iniciar entrevista"
                            >
                              <Star className="h-4 w-4" />
                            </Button>
                          )}
                          <Button
                            variant="outline"
                            size="sm"
                            className="text-red-600 hover:text-red-700"
                            onClick={() => handleDeleteInterview(interview.id)}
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

export default Interviews;


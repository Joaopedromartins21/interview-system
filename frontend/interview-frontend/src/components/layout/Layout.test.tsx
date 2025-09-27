import { describe, it, expect, vi } from 'vitest'
import { render, screen, fireEvent } from '@testing-library/react'
import Layout from './Layout'

describe('Layout Component', () => {
  const mockOnNavigate = vi.fn()
  const mockChildren = <div>Test Content</div>

  beforeEach(() => {
    mockOnNavigate.mockClear()
  })

  it('renders the layout with header and navigation', () => {
    render(
      <Layout currentPage="dashboard" onNavigate={mockOnNavigate}>
        {mockChildren}
      </Layout>
    )

    // Verifica se o título está presente
    expect(screen.getByText('🎯 Sistema de Entrevistas')).toBeInTheDocument()
    
    // Verifica se os itens de menu estão presentes
    expect(screen.getByText('Dashboard')).toBeInTheDocument()
    expect(screen.getByText('Usuários')).toBeInTheDocument()
    expect(screen.getByText('Entrevistas')).toBeInTheDocument()
    expect(screen.getByText('Estatísticas')).toBeInTheDocument()
    
    // Verifica se o conteúdo filho é renderizado
    expect(screen.getByText('Test Content')).toBeInTheDocument()
  })

  it('highlights the current page in navigation', () => {
    render(
      <Layout currentPage="users" onNavigate={mockOnNavigate}>
        {mockChildren}
      </Layout>
    )

    const usersButton = screen.getByRole('button', { name: /usuários/i })
    
    // Verifica se o botão de usuários tem a classe ativa
    expect(usersButton).toHaveClass('bg-blue-600')
  })

  it('calls onNavigate when menu item is clicked', () => {
    render(
      <Layout currentPage="dashboard" onNavigate={mockOnNavigate}>
        {mockChildren}
      </Layout>
    )

    const interviewsButton = screen.getByRole('button', { name: /entrevistas/i })
    fireEvent.click(interviewsButton)

    expect(mockOnNavigate).toHaveBeenCalledWith('interviews')
  })

  it('renders all navigation menu items', () => {
    render(
      <Layout currentPage="dashboard" onNavigate={mockOnNavigate}>
        {mockChildren}
      </Layout>
    )

    const menuItems = [
      { text: 'Dashboard', id: 'dashboard' },
      { text: 'Usuários', id: 'users' },
      { text: 'Entrevistas', id: 'interviews' },
      { text: 'Estatísticas', id: 'stats' }
    ]

    menuItems.forEach(item => {
      const button = screen.getByRole('button', { name: new RegExp(item.text, 'i') })
      expect(button).toBeInTheDocument()
      
      fireEvent.click(button)
      expect(mockOnNavigate).toHaveBeenCalledWith(item.id)
    })

    // Verifica se onNavigate foi chamado para cada item
    expect(mockOnNavigate).toHaveBeenCalledTimes(menuItems.length)
  })

  it('displays the subtitle correctly', () => {
    render(
      <Layout currentPage="dashboard" onNavigate={mockOnNavigate}>
        {mockChildren}
      </Layout>
    )

    expect(screen.getByText('Demonstração Java EE + React')).toBeInTheDocument()
  })
})


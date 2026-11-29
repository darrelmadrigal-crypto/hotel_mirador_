USE [hotel_mirador]
GO
/****** Object:  Table [dbo].[estado_reserva]    Script Date: 22/11/2026 16:48:18 ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[estado_reserva](
    [id_estado] [int] IDENTITY(1,1) NOT NULL,
    [nombre] [varchar](20) NOT NULL,
    PRIMARY KEY CLUSTERED
(
[id_estado] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
    UNIQUE NONCLUSTERED
(
[nombre] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
/****** Object:  Table [dbo].[habitacion]    Script Date: 22/11/2026 16:48:18 ******/
    SET ANSI_NULLS ON
    GO
    SET QUOTED_IDENTIFIER ON
    GO
CREATE TABLE [dbo].[habitacion](
    [id_habitacion] [int] IDENTITY(1,1) NOT NULL,
    [id_tipo] [int] NOT NULL,
    [codigo] [varchar](15) NOT NULL,
    [ubicacion] [varchar](80) NULL,
    [estado] [varchar](20) NOT NULL,
    [observaciones] [varchar](255) NULL,
    PRIMARY KEY CLUSTERED
(
[id_habitacion] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
    UNIQUE NONCLUSTERED
(
[codigo] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
/****** Object:  Table [dbo].[huesped]    Script Date: 22/11/2026 16:48:18 ******/
    SET ANSI_NULLS ON
    GO
    SET QUOTED_IDENTIFIER ON
    GO
CREATE TABLE [dbo].[huesped](
    [id_huesped] [int] IDENTITY(1,1) NOT NULL,
    [identificacion] [varchar](30) NOT NULL,
    [nombre] [varchar](120) NOT NULL,
    [telefono] [varchar](25) NULL,
    [correo] [varchar](120) NULL,
    PRIMARY KEY CLUSTERED
(
[id_huesped] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
    UNIQUE NONCLUSTERED
(
[identificacion] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
/****** Object:  Table [dbo].[incidencia_sistema]    Script Date: 22/11/2026 16:48:18 ******/
    SET ANSI_NULLS ON
    GO
    SET QUOTED_IDENTIFIER ON
    GO
CREATE TABLE [dbo].[incidencia_sistema](
    [id_incidencia] [int] IDENTITY(1,1) NOT NULL,
    [reportado_por] [varchar](100) NOT NULL,
    [modulo] [varchar](60) NOT NULL,
    [descripcion] [varchar](500) NOT NULL,
    [fecha_envio] [datetime] NOT NULL,
    [estado] [varchar](20) NOT NULL,
    PRIMARY KEY CLUSTERED
(
[id_incidencia] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
/****** Object:  Table [dbo].[reserva]    Script Date: 22/11/2026 16:48:18 ******/
    SET ANSI_NULLS ON
    GO
    SET QUOTED_IDENTIFIER ON
    GO
CREATE TABLE [dbo].[reserva](
    [id_reserva] [int] IDENTITY(1,1) NOT NULL,
    [id_huesped] [int] NOT NULL,
    [id_habitacion] [int] NOT NULL,
    [id_estado] [int] NOT NULL,
    [fecha_entrada] [date] NOT NULL,
    [fecha_salida] [date] NOT NULL,
    [fecha_creacion] [datetime] NOT NULL,
    [observaciones] [varchar](255) NULL,
    PRIMARY KEY CLUSTERED
(
[id_reserva] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
/****** Object:  Table [dbo].[rol]    Script Date: 22/11/2026 16:48:18 ******/
    SET ANSI_NULLS ON
    GO
    SET QUOTED_IDENTIFIER ON
    GO
CREATE TABLE [dbo].[rol](
    [id_rol] [int] IDENTITY(1,1) NOT NULL,
    [nombre] [varchar](40) NOT NULL,
    [descripcion] [varchar](150) NULL,
    PRIMARY KEY CLUSTERED
(
[id_rol] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
    UNIQUE NONCLUSTERED
(
[nombre] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
/****** Object:  Table [dbo].[tipo_habitacion]    Script Date: 22/11/2026 16:48:18 ******/
    SET ANSI_NULLS ON
    GO
    SET QUOTED_IDENTIFIER ON
    GO
CREATE TABLE [dbo].[tipo_habitacion](
    [id_tipo] [int] IDENTITY(1,1) NOT NULL,
    [nombre] [varchar](60) NOT NULL,
    [descripcion] [varchar](200) NULL,
    [capacidad] [int] NOT NULL,
    [tarifa_base] [decimal](10, 2) NOT NULL,
    PRIMARY KEY CLUSTERED
(
[id_tipo] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
    UNIQUE NONCLUSTERED
(
[nombre] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
/****** Object:  Table [dbo].[usuario]    Script Date: 22/11/2026 16:48:18 ******/
    SET ANSI_NULLS ON
    GO
    SET QUOTED_IDENTIFIER ON
    GO
CREATE TABLE [dbo].[usuario](
    [id_usuario] [int] IDENTITY(1,1) NOT NULL,
    [id_rol] [int] NOT NULL,
    [nombre] [varchar](100) NOT NULL,
    [username] [varchar](50) NOT NULL,
    [password_hash] [varchar](255) NOT NULL,
    [activo] [bit] NOT NULL,
    PRIMARY KEY CLUSTERED
(
[id_usuario] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
    UNIQUE NONCLUSTERED
(
[username] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
    ) ON [PRIMARY]
    GO
ALTER TABLE [dbo].[habitacion] ADD  DEFAULT ('ACTIVA') FOR [estado]
    GO
ALTER TABLE [dbo].[incidencia_sistema] ADD  DEFAULT (getdate()) FOR [fecha_envio]
    GO
ALTER TABLE [dbo].[incidencia_sistema] ADD  DEFAULT ('PENDIENTE') FOR [estado]
    GO
ALTER TABLE [dbo].[reserva] ADD  DEFAULT (getdate()) FOR [fecha_creacion]
    GO
ALTER TABLE [dbo].[usuario] ADD  DEFAULT ((1)) FOR [activo]
    GO
ALTER TABLE [dbo].[habitacion]  WITH CHECK ADD FOREIGN KEY([id_tipo])
    REFERENCES [dbo].[tipo_habitacion] ([id_tipo])
    GO
ALTER TABLE [dbo].[reserva]  WITH CHECK ADD FOREIGN KEY([id_estado])
    REFERENCES [dbo].[estado_reserva] ([id_estado])
    GO
ALTER TABLE [dbo].[reserva]  WITH CHECK ADD FOREIGN KEY([id_habitacion])
    REFERENCES [dbo].[habitacion] ([id_habitacion])
    GO
ALTER TABLE [dbo].[reserva]  WITH CHECK ADD FOREIGN KEY([id_huesped])
    REFERENCES [dbo].[huesped] ([id_huesped])
    GO
ALTER TABLE [dbo].[usuario]  WITH CHECK ADD FOREIGN KEY([id_rol])
    REFERENCES [dbo].[rol] ([id_rol])
    GO
ALTER TABLE [dbo].[estado_reserva]  WITH CHECK ADD CHECK  (([nombre]='CANCELADA' OR [nombre]='CONFIRMADA' OR [nombre]='PENDIENTE'))
    GO
ALTER TABLE [dbo].[habitacion]  WITH CHECK ADD CHECK  (([estado]='MANTENIMIENTO' OR [estado]='ACTIVA'))
    GO
ALTER TABLE [dbo].[reserva]  WITH CHECK ADD CHECK  (([fecha_salida]>[fecha_entrada]))
    GO
ALTER TABLE [dbo].[tipo_habitacion]  WITH CHECK ADD CHECK  (([capacidad]>(0)))
    GO
ALTER TABLE [dbo].[tipo_habitacion]  WITH CHECK ADD CHECK  (([tarifa_base]>=(0)))
    GO

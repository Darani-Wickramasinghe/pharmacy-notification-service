CREATE TABLE public.notifications (
                                      notification_id UUID DEFAULT gen_random_uuid() NOT NULL,
                                      user_id UUID NOT NULL,
                                      notification_type VARCHAR(50) NOT NULL,
                                      title VARCHAR(255) NOT NULL,
                                      message TEXT NOT NULL,
                                      priority VARCHAR(30) DEFAULT 'NORMAL'::character varying NULL,
                                      is_read BOOLEAN DEFAULT false NULL,
                                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NULL,
                                      read_at TIMESTAMP NULL,
                                      CONSTRAINT notifications_pkey PRIMARY KEY (notification_id)
);

CREATE TABLE public.notification_deliveries (
                                                delivery_id UUID DEFAULT gen_random_uuid() NOT NULL,
                                                notification_id UUID NOT NULL,
                                                channel VARCHAR(30) NOT NULL,
                                                status VARCHAR(30) DEFAULT 'PENDING'::character varying NULL,
                                                sent_at TIMESTAMP NULL,
                                                error_message TEXT NULL,
                                                CONSTRAINT notification_deliveries_pkey PRIMARY KEY (delivery_id),
                                                CONSTRAINT fk_delivery_notification
                                                    FOREIGN KEY (notification_id)
                                                        REFERENCES public.notifications(notification_id)
                                                        ON DELETE CASCADE
);
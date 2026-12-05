CREATE TABLE canvases (
    id         uuid        PRIMARY KEY,
    name       text        NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TYPE node_type AS ENUM ('RECTANGLE', 'CIRCLE');

CREATE TABLE nodes (
    id         uuid             PRIMARY KEY,
    canvas_id  uuid             NOT NULL REFERENCES canvases (id) ON DELETE CASCADE,
    type       node_type        NOT NULL,
    z_index    integer          NOT NULL,
    x          double precision NOT NULL,
    y          double precision NOT NULL,
    width      double precision NOT NULL CHECK (width > 0),
    height     double precision NOT NULL CHECK (height > 0),
    created_at timestamptz      NOT NULL DEFAULT now(),
    updated_at timestamptz      NOT NULL DEFAULT now()
);

CREATE INDEX nodes_canvas_id_idx ON nodes (canvas_id);

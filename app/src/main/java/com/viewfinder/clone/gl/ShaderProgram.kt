package com.viewfinder.clone.gl

import android.opengl.GLES30
import android.util.Log

class ShaderProgram(vertexSrc: String, fragmentSrc: String) {
    val programId: Int

    init {
        val vs = compile(GLES30.GL_VERTEX_SHADER, vertexSrc)
        val fs = compile(GLES30.GL_FRAGMENT_SHADER, fragmentSrc)
        programId = GLES30.glCreateProgram()
        GLES30.glAttachShader(programId, vs)
        GLES30.glAttachShader(programId, fs)
        GLES30.glLinkProgram(programId)
        val status = IntArray(1)
        GLES30.glGetProgramiv(programId, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e("ShaderProgram", "Link error: ${GLES30.glGetProgramInfoLog(programId)}")
            GLES30.glDeleteProgram(programId)
        }
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
    }

    private fun compile(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e("ShaderProgram", "Compile error: ${GLES30.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    fun use() = GLES30.glUseProgram(programId)
    fun uniform(name: String): Int = GLES30.glGetUniformLocation(programId, name)

    companion object {
        const val WORLD_VS = """#version 300 es
            layout(location = 0) in vec3 aPos;
            layout(location = 1) in vec3 aNormal;
            layout(location = 2) in vec2 aUv;

            uniform mat4 uMVP;
            uniform mat4 uModel;

            out vec3 vNormal;
            out vec2 vUv;
            out vec3 vWorldPos;

            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                vWorldPos = wp.xyz;
                vNormal = mat3(uModel) * aNormal;
                vUv = aUv;
                gl_Position = uMVP * vec4(aPos, 1.0);
            }
        """

        const val WORLD_FS = """#version 300 es
            precision highp float;

            in vec3 vNormal;
            in vec2 vUv;
            in vec3 vWorldPos;

            uniform sampler2D uTex;
            uniform vec4 uTint;
            uniform vec3 uCamPos;
            uniform vec3 uLightDir;
            uniform vec3 uFogColor;
            uniform float uGrayscale;
            uniform float uPulse;
            uniform float uSpecStrength;

            out vec4 fragColor;

            void main() {
                vec3 N = normalize(vNormal);
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 H = normalize(L + V);

                float diff = max(dot(N, L), 0.0);
                float hemi = 0.5 + 0.5 * N.y;
                float spec = pow(max(dot(N, H), 0.0), 28.0) * uSpecStrength;
                float rim = pow(1.0 - max(dot(N, V), 0.0), 3.0) * 0.14;

                vec4 tex = texture(uTex, vUv) * uTint;
                vec3 skyAmb = vec3(0.96, 0.84, 0.90);
                vec3 gndAmb = vec3(0.46, 0.34, 0.40);
                vec3 ambient = mix(gndAmb, skyAmb, hemi) * 0.64;

                vec3 sunCol = vec3(1.0, 0.93, 0.86);
                vec3 lit = tex.rgb * (ambient + diff * sunCol * 0.62 + uPulse) + sunCol * (spec + rim);

                // Subtle B&W photo treatment matching Viewfinder placed photos
                if (uGrayscale > 0.5) {
                    float g = dot(lit, vec3(0.299, 0.587, 0.114));
                    g = smoothstep(0.03, 0.96, g) * 1.03;
                    lit = vec3(g);
                }

                // Distance-based pastel sunset atmospheric fog
                float dist = length(vWorldPos - uCamPos);
                float fog = clamp((dist - 12.0) / 36.0, 0.0, 0.78);
                vec3 finalRgb = mix(lit, uFogColor, fog);

                fragColor = vec4(finalRgb, tex.a);
            }
        """

        const val SKY_VS = """#version 300 es
            layout(location = 0) in vec2 aPos;
            out vec2 vUv;
            void main() {
                vUv = aPos * 0.5 + 0.5;
                gl_Position = vec4(aPos, 0.999, 1.0);
            }
        """

        const val SKY_FS = """#version 300 es
            precision mediump float;
            in vec2 vUv;
            uniform vec3 uTopColor;
            uniform vec3 uBottomColor;
            uniform float uTime;
            out vec4 fragColor;
            void main() {
                float t = clamp(vUv.y, 0.0, 1.0);
                vec3 col = mix(uBottomColor, uTopColor, smoothstep(0.12, 0.94, t));
                // Soft drifting sunset clouds
                float drift = uTime * 0.015;
                float c1 = sin((vUv.x + drift) * 7.0) * 0.035 + cos((vUv.x + drift * 0.6) * 13.0) * 0.02;
                float band1 = smoothstep(0.30 + c1, 0.48 + c1, t) * (1.0 - smoothstep(0.62, 0.84, t));
                col = mix(col, vec3(1.0, 0.92, 0.95), band1 * 0.30);
                // Distant pastel mountain silhouette band
                float mH = 0.24 + abs(sin(vUv.x * 5.2 + 0.7)) * 0.08 + cos(vUv.x * 11.4) * 0.025;
                float mMask = 1.0 - smoothstep(mH - 0.01, mH + 0.01, t);
                col = mix(col, vec3(0.76, 0.56, 0.66), mMask * 0.45);
                fragColor = vec4(col, 1.0);
            }
        """
    }
}

 varying highp vec2 textureCoordinate;
 
 uniform sampler2D inputImageTexture;
 const mediump vec3 luminanceWeighting = vec3(0.2125, 0.7154, 0.0721);
 const lowp vec3 base = vec3(220.0/255.0, 225.0/255.0, 95.0/255.0);

 uniform lowp float intensity;
 
 void main()
{
   // read the color of the current pixel out of the input texture
   lowp vec4 textureColor = texture2D(inputImageTexture, textureCoordinate);

   //Setting texture color
   //textureColor.rgb = ((pixelColor.rgb - 0.5f) * max(Contrast, 0)) + 0.5f;

   vec4 color;
   	if (intensity > 0.98)
   		color = vec4(0.8,0.8,0.8,1.0);
   	else if (intensity > 0.5)
   		color = vec4(0.4,0.4,0.8,1.0);
   	else if (intensity > 0.25)
   		color = vec4(0.2,0.2,0.4,1.0);
   	else
   		color = vec4(0.1,0.1,0.1,1.0);

   // setting the fragment's color
   gl_FragColor = color;
}
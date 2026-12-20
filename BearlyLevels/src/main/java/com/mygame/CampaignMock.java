/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;


import java.util.Random;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.TextureKey;
import com.jme3.audio.AudioData;
import com.jme3.audio.AudioNode;
import com.jme3.audio.LowPassFilter;
import com.jme3.input.controls.ActionListener;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.audio.Filter;
import com.jme3.effect.ParticleEmitter;
import com.jme3.effect.ParticleMesh;
import com.jme3.font.BitmapText;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.Trigger;
import com.jme3.light.LightProbe;
import com.jme3.math.Spline;
import com.jme3.math.Vector2f;
import com.jme3.post.FilterPostProcessor;
import com.jme3.post.filters.BloomFilter;
import com.jme3.post.filters.DepthOfFieldFilter;
import com.jme3.post.filters.FXAAFilter;
import com.jme3.post.filters.FogFilter;
import com.jme3.post.filters.LightScatteringFilter;
import com.jme3.texture.Texture.WrapMode;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.util.SkyFactory.EnvMapType;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;


import com.jme3.terrain.geomipmap.TerrainLodControl;
import com.jme3.terrain.geomipmap.TerrainQuad;
import com.jme3.terrain.geomipmap.lodcalc.DistanceLodCalculator;
import com.jme3.terrain.heightmap.AbstractHeightMap;
import com.jme3.terrain.heightmap.ImageBasedHeightMap;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.util.SkyFactory;
import com.jme3.renderer.queue.RenderQueue.ShadowMode;
import com.jme3.shader.VarType;
import com.jme3.shadow.DirectionalLightShadowRenderer;
import com.jme3.texture.Image;
import com.jme3.system.AppSettings;
import com.jme3.texture.Texture.MagFilter;
import com.jme3.texture.Texture.MinFilter;
import com.jme3.texture.TextureArray;
import com.jme3.water.WaterFilter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author colin
 */
public class CampaignMock extends SimpleApplication {

    private final Vector3f lightDir = new Vector3f(-4.9236743f, -1.27054665f, 5.896916f);
    private WaterFilter water;
    private TerrainQuad terrain;
    private Material matTerrain;
    private boolean triPlanar = false;

    private final int terrainSize = 512;
    private final int patchSize = 256;
    private final float dirtScale = 24;
    private final float darkRockScale = 24;
    private final float snowScale = 4f;// 64;
    private final float tileRoadScale = 64;
    private final float grassScale = 8f;//24;
    private final float marbleScale = 64;
    private final float gravelScale = 64;

    private final ColorRGBA tilesEmissiveColor = new ColorRGBA(0.12f, 0.02f, 0.23f, 0.85f); //dim magenta emission
    private final ColorRGBA marbleEmissiveColor = new ColorRGBA(0.0f, 0.0f, 1.0f, 1.0f); //fully saturated blue emission

    private AmbientLight ambientLight;
    private DirectionalLight directionalLight;
    private boolean isNight = false;

    private final float dayLightIntensity = 1.0f;
    private final float nightLightIntensity = 0.03f;

    private AudioNode waves;
    private final LowPassFilter aboveWaterAudioFilter = new LowPassFilter(1, 1);
    private final LowPassFilter underWaterAudioFilter = new LowPassFilter(0.5f, 0.1f);
    private boolean useDryFilter = true;

    private float time = 0.0f;
    private float waterHeight = 30.0f;
    private final float initialWaterHeight = 55f;
    private boolean underWater = false;

    // Campaign spline & camera flight state
    private final Map<Integer, CampaignCoords> levelStagesByIndex = new HashMap<>();
    private final List<Integer> sortedStageIndices = new ArrayList<>();
    private int currentCyclePos = 0;
    private int heightmapWidth = 512;
    private int heightmapHeight = 512;
    
    private FogFilter fog;

    private Spline activeFlightSpline;
    private Vector3f activeLookAt;
    private float flightElapsed = 0f;
    private float activeFlightDuration = 15f;
    private boolean flyingCamera = false;

    Node mainScene;

    public static void main(String[] args) {
        CampaignMock app = new CampaignMock();
        AppSettings settings = new AppSettings(true);
        settings.setTitle("Your Game Title");
        settings.setWidth(1920);
        settings.setHeight(1080);
        settings.setFullscreen(false);
        settings.setVSync(true);
        app.setSettings(settings);
        app.showSettings = false;
        System.out.println("In Main");
        app.start();
    }

    private void addTestVegetation() {
        System.out.println("Added trees");
        Random random = new Random(12345);

        
        
        
        Spatial treeModel = assetManager.loadModel(
            //"Models/Vegetation/tree01.glb"
        "ModelsTree/Treemesh/Tree.mesh.j3o"                
        );

        Node vegetationNode = new Node("Vegetation");
        mainScene.attachChild(vegetationNode);

        for (int i = 0; i < 100; i++) {

            int px = random.nextInt(heightmapWidth);
            int py = random.nextInt(heightmapHeight);

            Vector3f position = getTerrainHeightAtPixel(
                px,
                py,
                heightmapWidth,
                heightmapHeight
            );

            if (position.y < initialWaterHeight + 4f) {
              //  continue;
            }

            Vector3f normal = terrain.getNormal(
                new Vector2f(position.x, position.z)
            );

            if (normal == null || normal.y < 0.85f) {
               // continue;
            }

            Spatial tree = treeModel.clone();

            tree.setLocalTranslation(position);

            tree.rotate(
                0,
                random.nextFloat() * FastMath.TWO_PI,
                0
            );

            float scale = 0.8f + random.nextFloat() * 0.5f;

            tree.setLocalScale(scale);

            vegetationNode.attachChild(tree);
            System.out.println("Added tree at " + position);
        }
    }
    
    
    @Override
    public void simpleInitApp() {
         System.out.println("simpleInitApp");
        mainScene = new Node("Main Scene");
        rootNode.attachChild(mainScene);
        System.out.println("AsimpleInitApp ");
        configureCamera();
        createSky();
        setUpTerrain();
        setUpTerrainMaterial();
        createLights();
        createWaterFilter();
        addTestVegetation();
        setupPostFilters();      
        addAudioClip();
        setupUI();
        registerInputMappings();
        //addStuff();
        addCampaignCoords();
    }

    private Vector3f getTerrainHeightAtPixel(int px, int py, int imgWidth, int imgHeight) {
        return getTerrainHeightAtPixel(px, py, imgWidth, imgHeight, 0f);
    }

    private Vector3f getTerrainHeightAtPixel(int px, int py, int imgWidth, int imgHeight, float yOffset) {
        float u = (px + 0.5f) / imgWidth;
        float v = (py + 0.5f) / imgHeight;

        float localX = (u - 0.5f) * terrainSize;
        float localZ = (v - 0.5f) * terrainSize;

        Vector3f worldPt = terrain.localToWorld(new Vector3f(localX, 0f, localZ), null);
        float height = terrain.getHeight(new Vector2f(worldPt.x, worldPt.z));
        float finalY = Float.isNaN(height)
                ? (terrain.getWorldTranslation().y + yOffset)
                : (height + yOffset);

        return new Vector3f(worldPt.x, finalY, worldPt.z);
    }

    private void addCampaignCoords() {
        List<CampaignCoords> campCoords = new ArrayList<>();

        Vector3f dot1 = getTerrainHeightAtPixel(400, 218, 512, 512);
        Vector3f dot2 = getTerrainHeightAtPixel(313, 278, 512, 512);
        Vector3f dot3 = getTerrainHeightAtPixel(264, 210, 512, 512);
        Vector3f dot4 = getTerrainHeightAtPixel(256, 210, 512, 512);
        Vector3f dot5 = getTerrainHeightAtPixel(221, 291, 512, 512);

        List<DotCoord> routeDots = List.of(
                new DotCoord(1, 400, 218),
                new DotCoord(2, 313, 278),
                new DotCoord(3, 264, 210),
                new DotCoord(4, 256, 210),
                new DotCoord(5, 221, 291)
        );

        CampaignCoords c1 = new CampaignCoords(1, 1, CampaingnCoordsType.LAND,
                dot1.getX(), dot1.getY(), dot1.getZ(),
                dot2.getX(), dot2.getY(), dot2.getZ());
        c1.setDots(new ArrayList<>(routeDots));

        CampaignCoords c2 = new CampaignCoords(1, 2, CampaingnCoordsType.MEET,
                dot2.getX(), dot2.getY(), dot2.getZ(),
                dot3.getX(), dot3.getY(), dot3.getZ());
        c2.setDots(new ArrayList<>(routeDots.subList(1, routeDots.size())));

        CampaignCoords c3 = new CampaignCoords(1, 3, CampaingnCoordsType.TABLE,
                dot3.getX(), dot3.getY(), dot3.getZ(),
                dot4.getX(), dot4.getY(), dot4.getZ());
        c3.setDots(new ArrayList<>(routeDots.subList(2, routeDots.size())));

        CampaignCoords c4 = new CampaignCoords(1, 4, CampaingnCoordsType.SEAT,
                dot4.getX(), dot4.getY(), dot4.getZ(),
                dot5.getX(), dot5.getY(), dot5.getZ());
        c4.setDots(new ArrayList<>(routeDots.subList(3, routeDots.size())));

        CampaignCoords c5 = new CampaignCoords(1, 5, CampaingnCoordsType.COMPLETE,
                dot5.getX(), dot5.getY(), dot5.getZ(),
                dot4.getX(), dot4.getY(), dot4.getZ());
        c5.setDots(new ArrayList<>(routeDots));

        
        
        
        campCoords.add(c1);
        campCoords.add(c2);
        campCoords.add(c3);
        campCoords.add(c4);
        campCoords.add(c5);

        loadCampaignLevel(campCoords, 1, heightmapWidth, heightmapHeight);
    }

    public void loadCampaignLevel(List<CampaignCoords> allCoords, int targetLevel, int imgWidth, int imgHeight) {
        levelStagesByIndex.clear();
        sortedStageIndices.clear();
        currentCyclePos = 0;
        this.heightmapWidth = imgWidth;
        this.heightmapHeight = imgHeight;
        this.flyingCamera = false;

        for (CampaignCoords c : allCoords) {
            if (c.getCampaignLevel() == targetLevel) {
                levelStagesByIndex.put(c.getIndex(), c);
            }
        }

        sortedStageIndices.addAll(levelStagesByIndex.keySet());
        Collections.sort(sortedStageIndices);
    }

    /**
     * Cycles through the loaded animations for the active level uniformly.
     */
    public void cycleNextCampaignAnimation() {
        if (sortedStageIndices.isEmpty()) {
            return;
        }

        int stageIndex = sortedStageIndices.get(currentCyclePos);
        currentCyclePos = (currentCyclePos + 1) % sortedStageIndices.size();
        triggerCampaignStage(stageIndex);
    }

    public void triggerCampaignStage(int stageIndex) {
        CampaignCoords stage = levelStagesByIndex.get(stageIndex);
        if (stage == null) {
            return;
        }

        this.activeFlightSpline = buildCurveFromCampaignCoords(stage, heightmapWidth, heightmapHeight);
        if (activeFlightSpline.getControlPoints().isEmpty()) {
            this.flyingCamera = false;
            return;
        }

        this.activeLookAt = resolveLookAt(stage);
        this.activeFlightDuration = Math.max(0.1f, stage.getFlightDuration());
        this.flightElapsed = 0f;
        this.flyingCamera = true;

        // Keep mouse look enabled
        flyCam.setEnabled(true);

        Vector3f startPoint = resolveStartPoint(stage);
        Vector3f startPos = (startPoint != null)
                ? startPoint
                : activeFlightSpline.interpolate(0f, 0, null);

        cam.setLocation(startPos);
        if (activeLookAt != null) {
            cam.lookAt(activeLookAt, Vector3f.UNIT_Y);
        }
    }

    private Vector3f resolveStartPoint(CampaignCoords coords) {
        if (coords.getX() != null && coords.getY() != null && coords.getZ() != null) {
            return new Vector3f(coords.getX(), coords.getY(), coords.getZ());
        }
        return null;
    }

    private Vector3f resolveLookAt(CampaignCoords coords) {
        if (coords.getLookAtX() != null && coords.getLookAtY() != null && coords.getLookAtZ() != null) {
            return new Vector3f(coords.getLookAtX(), coords.getLookAtY(), coords.getLookAtZ());
        }
        return null;
    }

   private Spline buildCurveFromCampaignCoords(CampaignCoords coords, int imgWidth, int imgHeight) {
    List<DotCoord> sortedDots = new ArrayList<>(coords.getDots());
    sortedDots.sort(java.util.Comparator.comparingInt(DotCoord::getOrder));

    List<Vector3f> waypoints = new ArrayList<>();
    Vector3f startPoint = resolveStartPoint(coords);
    if (startPoint != null) {
        waypoints.add(startPoint);
    }

    for (DotCoord dot : sortedDots) {
        waypoints.add(getTerrainHeightAtPixel(dot.getPx(), dot.getPy(), imgWidth, imgHeight, coords.getYOffset()));
    }

    // Fallback if only 1 point exists so Spline always has at least 2 points
    if (waypoints.size() == 1) {
        waypoints.add(waypoints.get(0).clone());
    }

       Spline.SplineType type = Spline.SplineType.Bezier.CatmullRom;
    if ("BEZIER".equalsIgnoreCase(coords.getCurveType())) {
        int n = waypoints.size();
        // JME cubic Bezier expects 4, 7, 10... points (1 + 3*k)
        if (n >= 4 && (n - 1) % 3 == 0) {
            type = Spline.SplineType.Bezier.Bezier;
        }
    }

    return new Spline(type, waypoints, coords.getCurveTension(), coords.isClosedLoop());
}

    private void updateCameraFlight(float tpf) {
        if (!flyingCamera || activeFlightSpline == null) {
            return;
        }

        flightElapsed += tpf;
        float progress = Math.min(1f, flightElapsed / activeFlightDuration);

        List<Vector3f> controlPoints = activeFlightSpline.getControlPoints();
        int totalSegments = Math.max(1, controlPoints.size() - 1);
        float scaled = progress * totalSegments;
        int segIndex = Math.min(totalSegments - 1, (int) Math.floor(scaled));
        float segT = (progress >= 1f) ? 1f : (scaled - segIndex);

        Vector3f camPos = activeFlightSpline.interpolate(segT, segIndex, null);
        cam.setLocation(camPos);

        if (progress >= 1f) {
            flyingCamera = false;
        }
    }

    private void addStuff() {
        /** Explosion effect. Uses Texture from jme3-test-data library! */
        ParticleEmitter debrisEffect = new ParticleEmitter("Debris", ParticleMesh.Type.Triangle, 10);
        Material debrisMat = new Material(assetManager, "Common/MatDefs/Misc/Particle.j3md");
        debrisMat.setTexture("Texture", assetManager.loadTexture("Effects/Explosion/Debris.png"));
        debrisEffect.setMaterial(debrisMat);
        debrisEffect.setImagesX(3); debrisEffect.setImagesY(3); // 3x3 texture animation
        debrisEffect.setRotateSpeed(4);
        debrisEffect.setSelectRandomImage(true);
        debrisEffect.getParticleInfluencer().setInitialVelocity(new Vector3f(0, 4, 0));
        debrisEffect.setStartColor(new ColorRGBA(1f, 1f, 1f, 1f));
        debrisEffect.setGravity(0f, 6f, 0f);
        debrisEffect.getParticleInfluencer().setVelocityVariation(.60f);
        debrisEffect.getLocalTranslation().setY(200f);
        rootNode.attachChild(debrisEffect);
        debrisEffect.emitAllParticles();
    }

    private void configureCamera() {
        flyCam.setMoveSpeed(250f);
        cam.setFrustumFar(4000f);
        cam.setLocation(new Vector3f(-340.31592f, 120.04016f, 940.81192f));
        cam.lookAt(new Vector3f(-40, 60.5f, 1), Vector3f.UNIT_Y);
    }

   private void createLights() {
    LightProbe probe = (LightProbe) assetManager.loadAsset("Scenes/LightProbes/quarry_Probe.j3o");
    probe.setAreaType(LightProbe.AreaType.Spherical);
    probe.getArea().setRadius(2000);
    probe.getArea().setCenter(new Vector3f(0, 0, 0));
    mainScene.addLight(probe);

    // Warm golden afternoon sun (aligned with water's lightDir)
    directionalLight = new DirectionalLight();
    directionalLight.setDirection(new Vector3f(-0.45f, -0.65f, 0.55f).normalizeLocal());
    directionalLight.setColor(new ColorRGBA(1.0f, 0.94f, 0.82f, 1.0f).mult(1.35f));
    mainScene.addLight(directionalLight);

    // Soft sky-tinted ambient so shadowed sides stay rich instead of washed out
    ambientLight = new AmbientLight();
    ambientLight.setColor(new ColorRGBA(0.25f, 0.32f, 0.42f, 1.0f));
    mainScene.addLight(ambientLight);

    // Real cast shadows across cliffs, hills, and the dipped trail
       DirectionalLightShadowRenderer dlsr = new DirectionalLightShadowRenderer(assetManager, 2048, 3);
    dlsr.setLight(directionalLight);
    dlsr.setShadowIntensity(0.45f);
    viewPort.addProcessor(dlsr);
}



    private void createSky() {
        Spatial sky = SkyFactory.createSky(assetManager,
                "Scenes/Beach/FullskiesSunset0068.dds", EnvMapType.CubeMap);
        sky.setShadowMode(RenderQueue.ShadowMode.Cast.Off);
        mainScene.attachChild(sky);
    }

    private void setupUI() {
        setText(0, 50, "1 - Set Foam Texture to Foam.jpg");
        setText(0, 80, "2 - Set Foam Texture to Foam2.jpg");
        setText(0, 110, "3 - Set Foam Texture to Foam3.jpg");
        setText(0, 140, "4 - Turn Dry Filter under water On/Off");
        setText(0, 170, "5 - Cycle Campaign Animation");
        setText(0, 240, "PgUp - Larger Reflection Map");
        setText(0, 270, "PgDn - Smaller Reflection Map");
    }

    private void setText(int x, int y, String text) {
        BitmapText bmp = new BitmapText(guiFont);
        bmp.setText(text);
        bmp.setLocalTranslation(x, cam.getHeight() - y, 0);
        bmp.setColor(ColorRGBA.Red);
        guiNode.attachChild(bmp);
    }

    private void registerInputMappings() {
        addMapping("foam1", new KeyTrigger(keyInput.KEY_1));
        addMapping("foam2", new KeyTrigger(keyInput.KEY_2));
        addMapping("foam3", new KeyTrigger(keyInput.KEY_3));
        addMapping("dryFilter", new KeyTrigger(keyInput.KEY_4));
        addMapping("nextStage", new KeyTrigger(keyInput.KEY_5));
        addMapping("upRM", new KeyTrigger(keyInput.KEY_PGUP));
        addMapping("downRM", new KeyTrigger(keyInput.KEY_PGDN));
    }

    private void addMapping(String mappingName, Trigger... triggers) {
        inputManager.addMapping(mappingName, triggers);
        inputManager.addListener(actionListener, mappingName);
    }

    private final ActionListener actionListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (!isPressed) return;
            
             System.out.println(name);

            if (name.equals("foam1")) {
                water.setFoamTexture((Texture2D) assetManager.loadTexture("Common/MatDefs/Water/Textures/foam.jpg"));

            } else if (name.equals("foam2")) {
                water.setFoamTexture((Texture2D) assetManager.loadTexture("Common/MatDefs/Water/Textures/foam2.jpg"));

            } else if (name.equals("foam3")) {
                water.setFoamTexture((Texture2D) assetManager.loadTexture("Common/MatDefs/Water/Textures/foam3.jpg"));

            } else if (name.equals("upRM")) {
                water.setReflectionMapSize(Math.min(water.getReflectionMapSize() * 2, 4096));
                System.out.println("Reflection map size : " + water.getReflectionMapSize());

            } else if (name.equals("downRM")) {
                water.setReflectionMapSize(Math.max(water.getReflectionMapSize() / 2, 32));
                System.out.println("Reflection map size : " + water.getReflectionMapSize());

            } else if (name.equals("dryFilter")) {
                useDryFilter = !useDryFilter;

            } else if (name.equals("nextStage")) {
                System.out.println("[Campaign] KEY_5 pressed, stages loaded: " + sortedStageIndices.size());
                cycleNextCampaignAnimation();
            }
        }
    };
private void setupPostFilters() {
    BloomFilter bloom = new BloomFilter();
    bloom.setExposurePower(55);
    bloom.setBloomIntensity(0.4f); // gentler sun bloom
    
    

    FilterPostProcessor fpp = new FilterPostProcessor(assetManager);
    fpp.addFilter(water);
    fpp.addFilter(bloom);
    // Removed DepthOfFieldFilter and LightScatteringFilter (they caused the close haze/blur)
    fpp.addFilter(new FXAAFilter());
    
    fog=new FogFilter();
    fog.setFogColor(new ColorRGBA(0.9f, 0.9f, 0.9f, 1.0f));
    fog.setFogDistance(800);
    fog.setFogDensity(1f);
    fpp.addFilter(fog);

    int numSamples = getContext().getSettings().getSamples();
    if (numSamples > 0) {
        fpp.setNumSamples(numSamples);
    }
    viewPort.addProcessor(fpp);
}

    private void createWaterFilter() {
        //Water Filter
        water = new WaterFilter(rootNode, lightDir);
        water.setWaterColor(new ColorRGBA().setAsSrgb(0.0078f, 0.3176f, 0.5f, 1.0f));
        water.setDeepWaterColor(new ColorRGBA().setAsSrgb(0.0039f, 0.00196f, 0.145f, 1.0f));
        // water.setWaterColor(new ColorRGBA().setAsSrgb(0.298f, 0.682f, 0.678f, 1.0f));
        //water.setDeepWaterColor(new ColorRGBA().setAsSrgb(0.169f, 0.561f, 0.604f, 1.0f));
        water.setUnderWaterFogDistance(80);
        water.setWaterTransparency(0.12f);
        water.setFoamIntensity(0.4f);
        water.setFoamHardness(0.3f);
        water.setFoamExistence(new Vector3f(0.8f, 8f, 1f));
        water.setReflectionDisplace(50);
        water.setRefractionConstant(0.25f);
        water.setColorExtinction(new Vector3f(30, 50, 70));
        water.setCausticsIntensity(0.4f);
        water.setWaveScale(0.003f);
        water.setMaxAmplitude(2f);
        water.setFoamTexture((Texture2D) assetManager.loadTexture("Common/MatDefs/Water/Textures/foam2.jpg"));
        water.setRefractionStrength(0.2f);
        water.setWaterHeight(initialWaterHeight);
    }

    private void setUpTerrain() {
        // HEIGHTMAP image (for the terrain heightmap)
        TextureKey hmKey = new TextureKey("Textures/terrain/1/terrain_gs.pngsssss", true);
        Texture heightMapImage = assetManager.loadTexture(hmKey);
        if (heightMapImage != null && heightMapImage.getImage() != null) {
            heightmapWidth = heightMapImage.getImage().getWidth();
            heightmapHeight = heightMapImage.getImage().getHeight();
        }

        // CREATE HEIGHTMAP
        AbstractHeightMap heightmap = null;
        try {
            heightmap = new ImageBasedHeightMap(heightMapImage.getImage(), 1f);
            heightmap.load();
            heightmap.smooth(0.9f, 1);

        } catch (Exception e) {
            e.printStackTrace();
        }

        terrain = new TerrainQuad("terrain", patchSize + 1, terrainSize + 1, heightmap.getHeightMap());
        TerrainLodControl control = new TerrainLodControl(terrain, getCamera());
        control.setLodCalculator(new DistanceLodCalculator(patchSize + 1, 2.7f));
        terrain.addControl(control);
        terrain.setMaterial(matTerrain);
        terrain.setLocalTranslation(new Vector3f(0, 0, 0));
        terrain.setLocalScale(5f, 5f, 5f);
        terrain.setShadowMode(ShadowMode.CastAndReceive);
        mainScene.attachChild(terrain);
    }

    private void setWrapAndMipMaps(Texture texture) {
        texture.setWrap(WrapMode.Repeat);
        texture.setMinFilter(MinFilter.Trilinear);
        texture.setMagFilter(MagFilter.Bilinear);
    }

    private void setUpTerrainMaterial() {
        matTerrain = new Material(assetManager, "Common/MatDefs/Terrain/AdvancedPBRTerrain.j3md");

        matTerrain.setBoolean("useTriPlanarMapping", true);

        // ALPHA map (for splat textures)
        matTerrain.setTexture("AlphaMap", assetManager.loadTexture("Textures/terrain/1/splat/alpha1.png"));
        matTerrain.setTexture("AlphaMap_1", assetManager.loadTexture("Textures/terrain/1/splat/alpha2.png"));

        //ALBEDO MAPS
        Texture dirt = assetManager.loadTexture("Textures/terrain/1/dirt/Ground037_1K_Color.png");
        Texture darkRock = assetManager.loadTexture("Textures/terrain/1/rock/Rock035_1K_Color.png");
        Texture snow = assetManager.loadTexture("Textures/terrain/1/snow/Snow006_1K_Color.png");
        Texture gravel = assetManager.loadTexture("Textures/terrain/1/gravel/Gravel015_1K_Color.png");
        Texture grass = assetManager.loadTexture("Textures/terrain/1/grass/Ground037_1K_Color.png");
        Texture marble = assetManager.loadTexture("Textures/terrain/1/marble/Marble013_1K_Color.png");
        Texture tileRoad = assetManager.loadTexture("Textures/terrain/1/road/Tiles083_1K_Color.png");

        // NORMAL MAPS
        Texture normalMapDirt = assetManager.loadTexture("Textures/terrain/1/dirt/Ground036_1K_Normal.png");
        Texture normalMapDarkRock = assetManager.loadTexture("Textures/terrain/1/rock/Rock035_1K_Normal.png");
        Texture normalMapSnow = assetManager.loadTexture("Textures/terrain/1/snow/Snow006_1K_Normal.png");
        Texture normalMapGravel = assetManager.loadTexture("Textures/terrain/1/gravel/Gravel015_1K_Normal.png");
        Texture normalMapGrass = assetManager.loadTexture("Textures/terrain/1/grass/Ground037_1K_Normal.png");
        Texture normalMapMarble = assetManager.loadTexture("Textures/terrain/1/marble/Marble013_1K_Normal.png");
        Texture normalMapRoad = assetManager.loadTexture("Textures/terrain/1/road/Tiles083_1K_Normal.png");

        //PACKED METALLIC/ROUGHNESS / AMBIENT OCCLUSION / EMISSIVE INTENSITY MAPS
        Texture metallicRoughnessAoEiMapDirt = assetManager.loadTexture("Textures/terrain/1/dirt/Ground036_PackedMetallicRoughnessMap.png");
        Texture metallicRoughnessAoEiMapDarkRock = assetManager.loadTexture("Textures/terrain/1/rock/Rock035_PackedMetallicRoughnessMap.png");
        Texture metallicRoughnessAoEiMapSnow = assetManager.loadTexture("Textures/terrain/1/snow/Snow006_PackedMetallicRoughnessMap.png");
        Texture metallicRoughnessAoEiMapGravel = assetManager.loadTexture("Textures/terrain/1/gravel/Gravel_015_PackedMetallicRoughnessMap.png");
        Texture metallicRoughnessAoEiMapGrass = assetManager.loadTexture("Textures/terrain/1/grass/Ground037_PackedMetallicRoughnessMap.png");
        Texture metallicRoughnessAoEiMapMarble = assetManager.loadTexture("Textures/terrain/1/marble/Marble013_PackedMetallicRoughnessMap.png");
        Texture metallicRoughnessAoEiMapRoad = assetManager.loadTexture("Textures/terrain/1/road/Tiles083_PackedMetallicRoughnessMap.png");

        List<Image> albedoImages = new ArrayList<>();
        List<Image> normalMapImages = new ArrayList<>();
        List<Image> metallicRoughnessAoEiMapImages = new ArrayList<>();

        albedoImages.add(dirt.getImage());  //0
        albedoImages.add(darkRock.getImage()); //1
        albedoImages.add(snow.getImage()); //2
        albedoImages.add(tileRoad.getImage()); //3
        albedoImages.add(grass.getImage()); //4
        albedoImages.add(marble.getImage()); //5
        albedoImages.add(gravel.getImage()); //6

        normalMapImages.add(normalMapDirt.getImage());  //0
        normalMapImages.add(normalMapDarkRock.getImage());  //1
        normalMapImages.add(normalMapSnow.getImage());  //2
        normalMapImages.add(normalMapRoad.getImage());   //3
        normalMapImages.add(normalMapGrass.getImage());   //4
        normalMapImages.add(normalMapMarble.getImage());   //5
        normalMapImages.add(normalMapGravel.getImage());   //6

        metallicRoughnessAoEiMapImages.add(metallicRoughnessAoEiMapDirt.getImage());  //0
        metallicRoughnessAoEiMapImages.add(metallicRoughnessAoEiMapDarkRock.getImage());  //1
        metallicRoughnessAoEiMapImages.add(metallicRoughnessAoEiMapSnow.getImage());  //2
        metallicRoughnessAoEiMapImages.add(metallicRoughnessAoEiMapRoad.getImage());   //3
        metallicRoughnessAoEiMapImages.add(metallicRoughnessAoEiMapGrass.getImage());   //4
        metallicRoughnessAoEiMapImages.add(metallicRoughnessAoEiMapMarble.getImage());   //5
        metallicRoughnessAoEiMapImages.add(metallicRoughnessAoEiMapGravel.getImage());   //6

        TextureArray albedoTextureArray = new TextureArray(albedoImages);
        TextureArray normalParallaxTextureArray = new TextureArray(normalMapImages);
        TextureArray metallicRoughnessAoEiTextureArray = new TextureArray(metallicRoughnessAoEiMapImages);

        setWrapAndMipMaps(albedoTextureArray);
        setWrapAndMipMaps(normalParallaxTextureArray);
        setWrapAndMipMaps(metallicRoughnessAoEiTextureArray);

        matTerrain.setParam("AlbedoTextureArray", VarType.TextureArray, albedoTextureArray);
        matTerrain.setParam("NormalParallaxTextureArray", VarType.TextureArray, normalParallaxTextureArray);
        matTerrain.setParam("MetallicRoughnessAoEiTextureArray", VarType.TextureArray, metallicRoughnessAoEiTextureArray);

        matTerrain.setInt("AlbedoMap_0", 0);
        matTerrain.setFloat("AlbedoMap_0_scale", dirtScale);
        matTerrain.setFloat("Roughness_0", 1);
        matTerrain.setFloat("Metallic_0", 0.02f);

        matTerrain.setInt("AlbedoMap_1", 1);
        matTerrain.setFloat("AlbedoMap_1_scale", darkRockScale);
        matTerrain.setFloat("Roughness_1", 1);
        matTerrain.setFloat("Metallic_1", 0.04f);

        matTerrain.setInt("AlbedoMap_2", 2);
        matTerrain.setFloat("AlbedoMap_2_scale", snowScale);
        matTerrain.setFloat("Roughness_2", 0.72f);
        matTerrain.setFloat("Metallic_2", 0.12f);

        matTerrain.setInt("AlbedoMap_3", 3);
        matTerrain.setFloat("AlbedoMap_3_scale", tileRoadScale);
        matTerrain.setFloat("Roughness_3", 1);
        matTerrain.setFloat("Metallic_3", 0.04f);

        matTerrain.setInt("AlbedoMap_4", 4);
        matTerrain.setFloat("AlbedoMap_4_scale", grassScale);
        matTerrain.setFloat("Roughness_4", 1);
        matTerrain.setFloat("Metallic_4", 0);

        matTerrain.setInt("AlbedoMap_5", 5);
        matTerrain.setFloat("AlbedoMap_5_scale", marbleScale);
        matTerrain.setFloat("Roughness_5", 1);
        matTerrain.setFloat("Metallic_5", 0.2f);

        matTerrain.setInt("AlbedoMap_6", 6);
        matTerrain.setFloat("AlbedoMap_6_scale", gravelScale);
        matTerrain.setFloat("Roughness_6", 1);
        matTerrain.setFloat("Metallic_6", 0.01f);

        matTerrain.setInt("NormalMap_0", 0);
        matTerrain.setInt("NormalMap_1", 1);
        matTerrain.setInt("NormalMap_2", 2);
        matTerrain.setInt("NormalMap_3", 3);
        matTerrain.setInt("NormalMap_4", 4);
        matTerrain.setInt("NormalMap_5", 5);
        matTerrain.setInt("NormalMap_6", 6);

        matTerrain.setInt("MetallicRoughnessMap_0", 0);
        matTerrain.setInt("MetallicRoughnessMap_1", 1);
        matTerrain.setInt("MetallicRoughnessMap_2", 2);
        matTerrain.setInt("MetallicRoughnessMap_3", 3);
        matTerrain.setInt("MetallicRoughnessMap_4", 4);
        matTerrain.setInt("MetallicRoughnessMap_5", 5);
        matTerrain.setInt("MetallicRoughnessMap_6", 6);

        terrain.setMaterial(matTerrain);
    }

    @Override
    public void simpleUpdate(float tpf) {
        time += tpf;
        waterHeight = (float) Math.cos(((time * 0.6f) % FastMath.TWO_PI)) * 1.5f;
        water.setWaterHeight(initialWaterHeight + waterHeight);
        underWater = water.isUnderWater();
        updateAudio();
        updateCameraFlight(tpf);

        float currentLightIntensity = ambientLight.getColor().getRed();
        float incrementPerFrame = tpf * 0.3f;

        if (isNight) {
            if (ambientLight.getColor().getRed() > nightLightIntensity) {
                currentLightIntensity -= incrementPerFrame;
                if (currentLightIntensity < nightLightIntensity) {
                    currentLightIntensity = nightLightIntensity;
                }

                ambientLight.getColor().set(currentLightIntensity, currentLightIntensity, currentLightIntensity, 1.0f);
                directionalLight.getColor().set(currentLightIntensity, currentLightIntensity, currentLightIntensity, 1.0f);
            }
        } else {
            if (ambientLight.getColor().getRed() < dayLightIntensity) {
                currentLightIntensity += incrementPerFrame;
                if (currentLightIntensity > dayLightIntensity) {
                    currentLightIntensity = dayLightIntensity;
                }

                ambientLight.getColor().set(currentLightIntensity, currentLightIntensity, currentLightIntensity, 1.0f);
                directionalLight.getColor().set(currentLightIntensity, currentLightIntensity, currentLightIntensity, 1.0f);
            }
        }
    }

    private ColorRGBA coreForType(CampaingnCoordsType type) {
    if (type == null) {
        return new ColorRGBA(1.0f, 0.98f, 0.85f, 1.0f);
    }
    switch (type) {
        case LAND:     return new ColorRGBA(1.0f, 1.0f, 1.0f, 1.0f);   // crisp white
        case MEET:     return new ColorRGBA(1.0f, 0.85f, 0.8f, 1.0f);  // warm rose-white core
        case TABLE:    return new ColorRGBA(0.85f, 1.0f, 0.88f, 1.0f); // pale mint core
        case SEAT:     return new ColorRGBA(0.85f, 0.95f, 1.0f, 1.0f); // ice-blue core
        case COMPLETE: return new ColorRGBA(1.0f, 0.98f, 0.7f, 1.0f);  // bright gold core
        default:       return new ColorRGBA(1.0f, 0.98f, 0.85f, 1.0f);
    }
}

private ColorRGBA glowForType(CampaingnCoordsType type) {
    if (type == null) {
        return new ColorRGBA(0.25f, 0.75f, 1.0f, 1.0f);
    }
    switch (type) {
        case LAND:     return new ColorRGBA(0.65f, 0.8f, 1.0f, 1.0f);  // soft cool white-blue halo
        case MEET:     return new ColorRGBA(1.0f, 0.2f, 0.15f, 1.0f);  // crimson halo
        case TABLE:    return new ColorRGBA(0.15f, 0.95f, 0.4f, 1.0f); // emerald halo
        case SEAT:     return new ColorRGBA(0.15f, 0.55f, 1.0f, 1.0f); // deep blue halo
        case COMPLETE: return new ColorRGBA(1.0f, 0.75f, 0.1f, 1.0f);  // amber-gold halo
        default:       return new ColorRGBA(0.25f, 0.75f, 1.0f, 1.0f);
    }
}
    
    
    private void addAudioClip() {
        underWater = cam.getLocation().y < waterHeight;

        waves = new AudioNode(assetManager, "Sound/Environment/Ocean Waves.ogg", AudioData.DataType.Buffer.Buffer);
        waves.setLooping(true);
        updateAudio();
        waves.play();
    }

    /**
     * Update the audio settings (dry filter and reverb)
     * based on boolean fields ({@code underWater} and {@code useDryFilter}).
     */
    private void updateAudio() {
        Filter newDryFilter;
        if (!useDryFilter) {
            newDryFilter = null;
        } else if (underWater) {
            newDryFilter = underWaterAudioFilter;
        } else {
            newDryFilter = aboveWaterAudioFilter;
        }
        Filter oldDryFilter = waves.getDryFilter();
        if (oldDryFilter != newDryFilter) {
            System.out.println("dry filter : " + newDryFilter);
            waves.setDryFilter(newDryFilter);
        }

        boolean newReverbEnabled = !underWater;
        boolean oldReverbEnabled = waves.isReverbEnabled();
        if (oldReverbEnabled != newReverbEnabled) {
            System.out.println("reverb enabled : " + newReverbEnabled);
            waves.setReverbEnabled(newReverbEnabled);
        }
    }
}
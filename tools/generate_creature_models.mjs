import { mkdir, writeFile } from "node:fs/promises";
import { dirname, join } from "node:path";
import { deflateSync } from "node:zlib";
import { fileURLToPath } from "node:url";

const root = fileURLToPath(new URL("../src/main/resources/assets/omnitrix/", import.meta.url));
const creatures = [
  ["Cinderkin", "D94B7B", "BDF9F0", "fire"],
  ["Frostveil", "A7B4FF", "FFD678", "frost"],
  ["Scentfang", "89745B", "F1A95B", "beast"],
  ["Prismantle", "27B7A7", "F4A8E8", "crystal"],
  ["Vectrix", "3A91A0", "F2C06B", "speed"],
  ["Pipvolt", "B0CFA2", "C96D4E", "small-tech"],
  ["Titanforge", "8F465C", "F0C777", "four-arm"],
  ["Mothmire", "8A9E47", "D9B6FF", "insect"],
  ["Abyssjaw", "315B71", "F3B87D", "aquatic"],
  ["Fluxweaver", "829A9C", "B6F275", "tech"],
  ["Wraithgale", "6B647F", "F7A7C6", "ghost"],
  ["Rollguard", "9E7C3A", "97D6D1", "shell"],
  ["Thornroot", "287E72", "E5C982", "plant"],
  ["Brambleflare", "4B7D62", "E8A15C", "flame-plant"],
  ["Echofold", "C2C5D0", "A78DF2", "sonic"],
  ["Stonebulk", "806D5A", "7FC7BC", "dino"],
  ["Skyrill", "D27879", "80DFD5", "ray"],
  ["Prismcore", "7867A8", "F0A45D", "crystal"],
  ["Synapsear", "B47445", "82D7ED", "electric"],
  ["Vinepouncer", "426B9B", "E4C16C", "ape"],
  ["Oozelet", "52B9A5", "E891B5", "slime"],
  ["Magnetide", "563C54", "7CE3E5", "magnetic"],
  ["Emberclaw", "A65367", "F2B16A", "feline"],
  ["Tideshield", "9B5E5D", "79D6CF", "aquatic-shell"],
  ["Sparkfin", "526E87", "94F0DB", "electric-ray"],
  ["Quarryback", "A88C4B", "76CDBB", "drill"],
  ["Galeplate", "667F67", "E9D7A5", "tortoise"],
  ["Furnaceborn", "45464B", "E88966", "furnace"],
  ["Chronoscale", "947142", "81B1D7", "clockwork"],
  ["Voltspine", "355D5B", "C9E66E", "conduit"],
  ["Brickmaw", "B65362", "A691D2", "block"],
  ["Gravemantle", "66544B", "8BE1D2", "gravity"],
  ["Springtalon", "6A8E54", "F0D86F", "hopper"],
  ["Sunburrow", "C6A84A", "709CCB", "beetle"],
  ["Dreammoth", "C879A1", "91D8DF", "moth"],
  ["Tunneltuft", "806744", "A9D382", "mole"],
  ["Aegishell", "8E7953", "C89FD1", "tank"],
  ["Talonrush", "795E50", "8FD5D2", "raptor"],
  ["Starflare", "6EA965", "F1A5D1", "cosmic"],
  ["Nullstar", "24283A", "E4D78A", "void"],
];

const faceNames = ["north", "east", "south", "west", "up", "down"];
const safeKey = (name) => name.toLowerCase().replace(/[^a-z0-9]+/g, "_").replace(/^_|_$/g, "");
const rgba = (hex) => [0, 2, 4].map((i) => Number.parseInt(hex.slice(i, i + 2), 16)).concat(255);
const mix = (a, b, amount) => a.map((value, i) => Math.round(value * (1 - amount) + b[i] * amount));

function crc32(bytes) {
  let crc = 0xffffffff;
  for (const byte of bytes) {
    crc ^= byte;
    for (let bit = 0; bit < 8; bit++) crc = (crc >>> 1) ^ (0xedb88320 & -(crc & 1));
  }
  return (crc ^ 0xffffffff) >>> 0;
}

function pngChunk(type, data) {
  const typeBytes = Buffer.from(type, "ascii");
  const length = Buffer.alloc(4);
  length.writeUInt32BE(data.length);
  const checksum = Buffer.alloc(4);
  checksum.writeUInt32BE(crc32(Buffer.concat([typeBytes, data])));
  return Buffer.concat([length, typeBytes, data, checksum]);
}

function makeTexture(creature, id) {
  const primary = rgba(creature[1]);
  const eye = rgba(creature[2]);
  const shadow = mix(primary, [15, 17, 26, 255], 0.48);
  const accent = mix(primary, eye, 0.38);
  const highlight = mix(primary, [255, 255, 255, 255], 0.48);
  const darkAccent = mix(accent, [18, 19, 28, 255], 0.4);
  const colors = [primary, shadow, accent, eye, highlight, darkAccent, mix(primary, eye, 0.68), [26, 28, 38, 255]];
  const scanlines = [];

  for (let y = 0; y < 64; y++) {
    const row = Buffer.alloc(1 + 64 * 4);
    row[0] = 0;
    for (let x = 0; x < 64; x++) {
      const paletteIndex = Math.floor(x / 8);
      const localX = x % 8;
      const localY = y % 8;
      const color = colors[paletteIndex];
      const pattern = (localX + localY + id + paletteIndex) % 7;
      const shade = pattern === 0 ? 1.12 : pattern === 3 ? 0.93 : 1;
      const offset = 1 + x * 4;
      for (let channel = 0; channel < 3; channel++) {
        row[offset + channel] = Math.max(0, Math.min(255, Math.round(color[channel] * shade)));
      }
      row[offset + 3] = 255;
    }
    scanlines.push(row);
  }

  const header = Buffer.alloc(13);
  header.writeUInt32BE(64, 0);
  header.writeUInt32BE(64, 4);
  header[8] = 8;
  header[9] = 6;
  return Buffer.concat([
    Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]),
    pngChunk("IHDR", header),
    pngChunk("IDAT", deflateSync(Buffer.concat(scanlines))),
    pngChunk("IEND", Buffer.alloc(0)),
  ]);
}

function cube(origin, size, material = 0, inflate = 0) {
  const uvX = material * 8;
  const uv = Object.fromEntries(faceNames.map((face) => [
    face, { uv: [uvX, 0], uv_size: [8, 8] },
  ]));
  return {
    origin: origin.map(Number),
    size: size.map(Number),
    uv,
    ...(inflate ? { inflate } : {}),
  };
}

function makeModel(creature, id) {
  const [, , , form] = creature;
  const bones = [{ name: "root", pivot: [0, 24, 0], cubes: [] }];
  const addBone = (name, pivot, cubes, rotation = [0, 0, 0], parent = "root") => {
    bones.push({ name, parent, pivot, rotation, cubes });
  };
  const addBox = (target, x, y, z, w, h, d, material = 0, inflate = 0) => {
    target.push(cube([x, y, z], [w, h, d], material, inflate));
  };

  const width = ["four-arm", "dino", "tank", "gravity", "furnace"].includes(form) ? 10 : 8;
  const headWidth = ["small-tech", "moth", "beetle"].includes(form) ? 7 : 8;
  const body = [];
  addBox(body, -width / 2, 8, -2.5, width, 12, 5, 0, 0.22);
  addBox(body, -width / 2 + 0.6, 8.5, -2.9, width - 1.2, 3.5, 5.8, 2, 0.12);
  addBox(body, -2.3, 12.2, -3.08, 4.6, 4.4, 0.24, 3, 0.04);
  addBox(body, -width / 2 + 0.8, 16, -2.7, width - 1.6, 2.6, 5.4, 1, 0.05);
  addBox(body, -width / 2 - 0.3, 9.2, -1.6, 1.2, 2.5, 3.2, 5, 0.12);
  addBox(body, width / 2 - 0.9, 9.2, -1.6, 1.2, 2.5, 3.2, 5, 0.12);
  addBone("body", [0, 12, 0], body);

  const head = [];
  addBox(head, -headWidth / 2, 0, -4, headWidth, 8, 8, 0, 0.12);
  addBox(head, -2.8, 2.3, -4.22, 1.8, 1.2, 0.45, 3);
  addBox(head, 1, 2.3, -4.22, 1.8, 1.2, 0.45, 3);
  addBox(head, -2.2, 5.2, -4.18, 4.4, 1.4, 0.42, 1);
  addBox(head, -1.6, 1.2, -4.3, 0.7, 0.5, 0.18, 4);
  addBox(head, 0.9, 1.2, -4.3, 0.7, 0.5, 0.18, 4);
  addBone("head", [0, 8, 0], head);

  const arm = (side, lower = false) => {
    const sign = side === "left" ? 1 : -1;
    const armCubes = [];
    const upperX = sign > 0 ? width / 2 - 1 : -width / 2 - 3;
    addBox(armCubes, upperX, lower ? 14 : 9, -2, 3.5, lower ? 5 : 6, 4, 0, 0.14);
    addBox(armCubes, upperX + sign * 0.2, lower ? 18.5 : 15, -2.2, 3.1, 4.4, 4.4, 1, 0.12);
    addBox(armCubes, upperX + sign * 0.25, lower ? 22.2 : 19.2, -2.4, 3.1, 2.2, 4.8, 2, 0.08);
    addBox(armCubes, upperX + sign * 0.2, lower ? 24 : 21.3, -2.8, 3.2, 1.4, 5.4, 5, 0.04);
    addBox(armCubes, upperX + sign * 0.2, lower ? 25 : 22.6, -2.6, 0.9, 1.6, 1.2, 4);
    addBox(armCubes, upperX + sign * 1.45, lower ? 25 : 22.6, -2.6, 0.9, 1.6, 1.2, 4);
    addBone(`${lower ? "lower_" : ""}${side}_arm`, [upperX + 1.5, lower ? 15 : 10, 0], armCubes);
  };
  arm("left");
  arm("right");

  const legs = (side) => {
    const sign = side === "left" ? 1 : -1;
    const x = sign > 0 ? 0 : -4;
    const legCubes = [];
    addBox(legCubes, x, 19, -2, 4, 6, 4, 0, 0.12);
    addBox(legCubes, x - 0.2, 24, -2.2, 4.4, 6, 4.4, 1, 0.12);
    addBox(legCubes, x - 0.5, 29, -3.5, 5, 2.5, 6.5, 2, 0.08);
    addBox(legCubes, x + 0.35, 29.4, -4.1, 0.8, 1.1, 1.4, 4);
    addBox(legCubes, x + 2.65, 29.4, -4.1, 0.8, 1.1, 1.4, 4);
    addBone(`${side}_leg`, [x + 2, 20, 0], legCubes);
  };
  legs("left");
  legs("right");

  const featureBone = (name, pivot, boxes, rotation = [0, 0, 0], parent = "root") =>
    addBone(name, pivot, boxes, rotation, parent);
  const feature = (name, pivot, boxes, rotation = [0, 0, 0], parent = "root") => {
    const target = [];
    for (const boxSpec of boxes) addBox(target, ...boxSpec);
    featureBone(name, pivot, target, rotation, parent);
  };

  switch (form) {
    case "fire":
    case "flame-plant":
      feature("cinder_crown", [0, 2, 0], [
        [-3.1, -2.8, -0.5, 1.8, 4.2, 2.2, 2],
        [-0.9, -4.3, -0.3, 1.8, 5.8, 2.0, 3],
        [1.3, -2.8, -0.5, 1.8, 4.2, 2.2, 2],
      ], [0, 0, (id % 2 ? 3 : -3)], "head");
      feature("back_vents", [0, 0, 0], [
        [-3.8, 8, 1.8, 1.3, 4.5, 1.4, 5],
        [2.5, 8, 1.8, 1.3, 4.5, 1.4, 5],
      ]);
      break;
    case "frost":
      feature("frost_spurs", [0, 0, 0], [
        [-5.7, 8, 0.4, 2, 6, 2.2, 3],
        [3.7, 8, 0.4, 2, 6, 2.2, 3],
        [-2.4, -2, 0.3, 1.2, 4, 1.4, 4],
        [1.2, -2, 0.3, 1.2, 4, 1.4, 4],
      ]);
      feature("ice_mantle", [-7, 10, 0], [[-7, 8, 0.1, 7, 11, 0.8, 6], [-8, 11, 0, 8, 7, 0.7, 3]], [0, 0, -12]);
      feature("ice_mantle_right", [7, 10, 0], [[0, 8, 0.1, 7, 11, 0.8, 6], [0, 11, 0, 8, 7, 0.7, 3]], [0, 0, 12]);
      break;
    case "beast":
    case "feline":
      feature("muzzle", [0, 3, 0], [[-2.6, 2.6, -5.3, 5.2, 2.8, 2.7, 2], [-1.4, 4.6, -5.7, 2.8, 0.7, 0.6, 4]], [0, 0, 0], "head");
      feature("ear_left", [-3, 1, 0], [[-3.4, -2.1, -0.2, 2, 3.5, 2, 2]], [0, 0, -18], "head");
      feature("ear_right", [3, 1, 0], [[1.4, -2.1, -0.2, 2, 3.5, 2, 2]], [0, 0, 18], "head");
      feature("tail", [0, 16, 2], [[-1.6, 13, 1.5, 3.2, 3, 7, 0], [-1.2, 12.3, 8, 2.4, 2.4, 6, 2], [-0.7, 11.7, 13, 1.4, 1.8, 3.2, 3]], [18, 0, 0]);
      feature("knuckle_claws", [-6, 18, 0], [[-6.1, 20, -3.3, 0.8, 2.4, 2.7, 4], [-4.6, 20, -3.3, 0.8, 2.4, 2.7, 4]]);
      break;
    case "crystal":
      feature("crystal_crown", [0, 2, 0], [[-1, -3.5, -0.4, 2, 5.5, 2, 3], [-4, 1, 0, 2, 4, 2, 6], [2, 1, 0, 2, 4, 2, 6]], [0, 0, id % 2 ? 8 : -8], "head");
      feature("shoulder_shards", [0, 0, 0], [[-6.5, 8.2, -1, 2.2, 5.5, 3.2, 3], [4.3, 8.2, -1, 2.2, 5.5, 3.2, 3], [-1, 8.5, 2.6, 2, 4.6, 2.2, 6]]);
      break;
    case "speed":
      feature("aero_visor", [0, 2, 0], [[-4.1, 2, -4.6, 8.2, 1.7, 1.2, 3]], [0, 0, 0], "head");
      feature("dorsal_fin", [0, 0, 1], [[-1, 7, 1, 2, 7, 2.2, 3], [-0.8, 12, 2.2, 1.6, 4, 3, 2]]);
      feature("heel_fins", [0, 0, 0], [[-4.6, 26, 1.8, 1.2, 3.5, 4.5, 3], [3.4, 26, 1.8, 1.2, 3.5, 4.5, 3]]);
      break;
    case "small-tech":
      feature("antenna_pair", [0, 1, 0], [[-2.8, -4.5, 0, 1.2, 5.5, 1.2, 5], [1.6, -4.5, 0, 1.2, 5.5, 1.2, 5], [-3.3, -5, -0.2, 2.2, 1.4, 1.8, 3], [1.1, -5, -0.2, 2.2, 1.4, 1.8, 3]], [0, 0, 0], "head");
      feature("backpack", [0, 11, 2], [[-3, 8, 1.8, 6, 6, 3.2, 5], [-1.8, 9, 5, 3.6, 3.5, 1.2, 3]]);
      break;
    case "four-arm":
      arm("left", true);
      arm("right", true);
      feature("shoulder_guard", [0, 0, 0], [[-6.7, 8, -1.8, 3.4, 3.3, 4.2, 2], [3.3, 8, -1.8, 3.4, 3.3, 4.2, 2]]);
      break;
    case "insect":
    case "moth":
      feature("antennae", [0, 1, 0], [[-2.5, -5, -0.2, 1, 5.2, 1, 5], [1.5, -5, -0.2, 1, 5.2, 1, 5], [-3.2, -5.6, -0.5, 2.1, 1.2, 1.5, 4], [1.1, -5.6, -0.5, 2.1, 1.2, 1.5, 4]], [0, 0, 0], "head");
      feature("wing_left", [-4, 9, 0], [[-11, 4, 0.2, 8, 10, 0.8, 3], [-10, 6, -0.2, 6, 6, 1, 6]], [0, -8, -18]);
      feature("wing_right", [4, 9, 0], [[3, 4, 0.2, 8, 10, 0.8, 3], [4, 6, -0.2, 6, 6, 1, 6]], [0, 8, 18]);
      feature("abdomen", [0, 16, 2], [[-3.2, 13, 1, 6.4, 6, 5, 2], [-2.2, 18, 3.2, 4.4, 4, 4, 1], [-0.7, 21, 6.5, 1.4, 5, 1.5, 5]]);
      break;
    case "aquatic":
    case "aquatic-shell":
      feature("gills", [0, 10, 0], [[-6.2, 9, -1.2, 1.5, 5, 4.2, 3], [-7.2, 9.5, -0.8, 1.1, 4, 3.6, 6], [4.7, 9, -1.2, 1.5, 5, 4.2, 3], [6.1, 9.5, -0.8, 1.1, 4, 3.6, 6]]);
      feature("tail_fin", [0, 16, 4], [[-2.5, 14, 3.5, 5, 4, 7, 0], [-4.6, 12.5, 8, 2.1, 7, 1.4, 3], [0.4, 12.5, 8, 2.1, 7, 1.4, 3]], [18, 0, 0]);
      if (form === "aquatic-shell") feature("back_shell", [0, 0, 0], [[-5.3, 7.5, 2.1, 10.6, 11, 2.6, 5], [-4.4, 8.5, 4.3, 8.8, 8.5, 1.4, 2]]);
      break;
    case "tech":
    case "conduit":
      feature("sensor_crown", [0, 1, 0], [[-1, -4, -0.2, 2, 5.2, 1.3, 5], [-4.4, -1, -0.3, 2.2, 1.2, 1.2, 3], [2.2, -1, -0.3, 2.2, 1.2, 1.2, 3]], [0, 0, 0], "head");
      feature("forearm_modules", [-6, 15, 0], [[-6.5, 14, -2.8, 3.8, 4, 5.6, 5], [-6.1, 15, -3.2, 3, 2, 0.8, 3]]);
      feature("cable_spine", [0, 10, 2], [[-1.3, 8, 2.1, 2.6, 9, 2.5, 5], [-2.7, 12, 4, 1.4, 5, 3.2, 3], [1.3, 12, 4, 1.4, 5, 3.2, 3]]);
      break;
    case "ghost":
      feature("hood_ridges", [0, 1, 0], [[-4.6, -1.4, -0.5, 2, 5.5, 2.5, 1], [2.6, -1.4, -0.5, 2, 5.5, 2.5, 1]], [0, 0, 0], "head");
      feature("shroud", [0, 15, 0], [[-4.4, 8, 2, 8.8, 10, 2, 6], [-3.3, 16, 3.5, 6.6, 9, 3, 1]]);
      feature("wisp", [0, 21, 4], [[-2, 18, 5, 4, 4, 5, 3], [-1.2, 20, 9, 2.4, 3, 4, 6]], [22, 0, 0]);
      break;
    case "shell":
    case "tank":
    case "tortoise":
      feature("carapace", [0, 0, 0], [[-5.5, 7.2, 1.7, 11, 12, 3.5, 5], [-4.7, 8.2, 4.4, 9.4, 9.2, 1.8, 2], [-3.5, 9.2, 6, 7, 6.8, 1.1, 6]]);
      feature("shell_spikes", [0, 0, 0], [[-4, 5.5, 2.3, 1.2, 3.4, 1.2, 3], [-0.6, 4.8, 2.2, 1.2, 4.4, 1.2, 3], [2.8, 5.5, 2.3, 1.2, 3.4, 1.2, 3]]);
      if (form === "tortoise") {
        feature("flipper_left", [-4, 11, 0], [[-8.5, 9, -1, 5, 4, 8, 3]], [0, 0, -14]);
        feature("flipper_right", [4, 11, 0], [[3.5, 9, -1, 5, 4, 8, 3]], [0, 0, 14]);
      }
      if (form === "tank") feature("face_plate", [0, 1, 0], [[-4.4, 1.5, -4.8, 8.8, 4, 1.4, 5]], [0, 0, 0], "head");
      break;
    case "plant":
      feature("leaf_crown", [0, 1, 0], [[-5, -1.5, 0, 4, 2, 2, 3], [-2, -3.5, 0, 4, 4, 2, 6], [1, -1.5, 0, 4, 2, 2, 3]], [0, 0, 0], "head");
      feature("vine_wrap", [0, 0, 0], [[-4.5, 10, -2.9, 1.2, 8, 1.1, 5], [3.3, 11, -2.9, 1.2, 7, 1.1, 5], [-3.8, 15, -3.1, 7.6, 1.2, 1.1, 3]]);
      break;
    case "sonic":
      feature("resonance_discs", [0, 0, 0], [[-6.4, 9, -2, 2.5, 6, 4, 5], [3.9, 9, -2, 2.5, 6, 4, 5], [-5.8, 10, -2.5, 1.2, 4, 0.8, 3], [4.6, 10, -2.5, 1.2, 4, 0.8, 3]]);
      feature("wave_crest", [0, 0, 0], [[-4.5, -2.3, 0.2, 2, 4, 1.6, 3], [-1, -3.6, 0.2, 2, 5.3, 1.6, 5], [2.5, -2.3, 0.2, 2, 4, 1.6, 3]], [0, 0, 0], "head");
      break;
    case "dino":
      feature("dorsal_plates", [0, 0, 1], [[-4, 7, 1.8, 2, 4.2, 2.5, 3], [-2, 5.5, 2.2, 4, 5.8, 2.7, 2], [2, 7, 1.8, 2, 4.2, 2.5, 3]]);
      feature("heavy_tail", [0, 17, 2], [[-2.6, 14, 1.5, 5.2, 5, 8, 0], [-2, 15, 8, 4, 4, 6, 2], [-1.3, 16, 13, 2.6, 3, 5, 3]], [14, 0, 0]);
      feature("jaw_guard", [0, 5, 0], [[-3.5, 5, -4.8, 7, 2, 2, 2]], [0, 0, 0], "head");
      break;
    case "ray":
    case "electric-ray":
      feature("wing_left", [-4, 10, 0], [[-13, 7, -0.4, 10, 7, 1.2, 3], [-11.5, 12.5, 0, 8, 4, 1, 6]], [0, 0, -12]);
      feature("wing_right", [4, 10, 0], [[3, 7, -0.4, 10, 7, 1.2, 3], [3.5, 12.5, 0, 8, 4, 1, 6]], [0, 0, 12]);
      feature("streamer_left", [-2, 18, 2], [[-3, 17, 2, 1, 10, 1, 5], [-4.8, 25, 2, 2.8, 1.5, 1, 3]]);
      feature("streamer_right", [2, 18, 2], [[2, 17, 2, 1, 10, 1, 5], [2, 25, 2, 2.8, 1.5, 1, 3]]);
      break;
    case "electric":
    case "magnetic":
    case "gravity":
    case "cosmic":
    case "void":
      feature("crown_array", [0, 1, 0], [[-3.8, -3, 0, 1.2, 5, 1.2, 5], [-0.6, -4.4, 0, 1.2, 6.4, 1.2, 3], [2.6, -3, 0, 1.2, 5, 1.2, 5]], [0, 0, 0], "head");
      feature("radiant_core", [0, 11, -2], [[-3.2, 9.5, -3.4, 6.4, 6, 1.1, 3], [-2.2, 10.5, -4.1, 4.4, 4, 0.9, 4]]);
      feature("orbit_left", [-7, 13, 0], [[-8.2, 11.4, -1, 2.4, 2.4, 2.4, 5]], [0, 0, 28]);
      feature("orbit_right", [7, 13, 0], [[5.8, 11.4, -1, 2.4, 2.4, 2.4, 5]], [0, 0, -28]);
      if (form === "gravity" || form === "void") {
        feature("halo", [0, 7, 0], [[-6.4, -6.4, 3, 1.1, 1.1, 1.1, 3], [5.3, -6.4, 3, 1.1, 1.1, 1.1, 3], [-0.5, -7, 3, 1, 1, 1, 4]]);
      }
      if (form === "void") feature("void_shards", [0, 0, 0], [[-7, 8, -1, 2, 5, 2, 5], [5, 8, 1, 2, 5, 2, 6], [-1, 16, 3, 2, 4, 2, 3]]);
      break;
    case "ape":
      feature("long_forearms", [-7, 12, 0], [[-7.5, 12, -2.5, 4.8, 9, 4.8, 1], [-7.7, 20, -3, 5.2, 3, 5.5, 2]], [0, 0, -6]);
      feature("long_tail", [0, 16, 2], [[-1.5, 13, 2, 3, 4, 8, 0], [-1.1, 14, 8, 2.2, 3, 7, 5], [-0.8, 15, 14, 1.6, 2, 5, 3]], [22, 0, 0]);
      break;
    case "slime":
      feature("gel_droplets", [0, 0, 0], [[-5.6, 13, -2.4, 2, 6, 2.5, 6], [3.6, 11, -1.7, 2, 8, 2.5, 3], [-3.3, 18, 1.7, 6.6, 4, 2.4, 2]]);
      feature("fluid_tendrils", [-5, 17, 0], [[-6.1, 20, -1, 1.2, 7, 1.2, 3], [-5, 25, -1.8, 3.2, 1.2, 2.8, 6]]);
      break;
    case "drill":
      feature("drill_left", [-6, 18, 0], [[-6.4, 16, -3, 4, 5, 4, 5], [-6, 20, -3.4, 3.2, 2, 3.2, 3], [-5.7, 22, -3.2, 2.6, 2.4, 2.6, 4], [-5.3, 24.4, -2.8, 1.8, 2.4, 1.8, 3]]);
      feature("drill_right", [6, 18, 0], [[2.4, 16, -3, 4, 5, 4, 5], [2.8, 20, -3.4, 3.2, 2, 3.2, 3], [3.1, 22, -3.2, 2.6, 2.4, 2.6, 4], [3.5, 24.4, -2.8, 1.8, 2.4, 1.8, 3]]);
      break;
    case "furnace":
      feature("chimney_vents", [0, 0, 0], [[-4.4, 4, 1.5, 2, 6, 2, 5], [2.4, 4, 1.5, 2, 6, 2, 5], [-3.4, 6, 3.4, 6.8, 3.8, 1, 3]]);
      feature("furnace_door", [0, 11, 0], [[-2.6, 10, -3.2, 5.2, 5, 1, 5], [-1.4, 11, -3.8, 2.8, 2.8, 0.7, 4]]);
      break;
    case "clockwork":
      feature("clock_face", [0, 0, 0], [[-3.4, 10, -3.2, 6.8, 6.8, 1, 5], [-0.4, 10.4, -3.8, 0.8, 4, 0.7, 3], [-1.6, 12, -3.9, 3.2, 0.8, 0.8, 4]]);
      feature("gear_left", [-5, 10, 0], [[-6.6, 9, -2.3, 3.2, 3.2, 4.6, 5], [-6.1, 8, -2.8, 2.2, 5.2, 5.6, 3]]);
      feature("gear_right", [5, 10, 0], [[3.4, 9, -2.3, 3.2, 3.2, 4.6, 5], [3.9, 8, -2.8, 2.2, 5.2, 5.6, 3]]);
      break;
    case "block":
      feature("modular_shoulder_left", [-5, 10, 0], [[-7, 7, -2, 4, 5, 5, 2], [-6.2, 8, -2.7, 2.4, 3, 1, 3]]);
      feature("modular_shoulder_right", [5, 10, 0], [[3, 7, -2, 4, 5, 5, 2], [3.8, 8, -2.7, 2.4, 3, 1, 3]]);
      feature("floating_blocks", [0, 0, 0], [[-6.5, 18, 0, 2.5, 2.5, 2.5, 5], [4, 15, 1, 2.5, 2.5, 2.5, 3], [-1.2, 7, 2, 2.4, 2.4, 2.4, 6]]);
      break;
    case "hopper":
      feature("spring_thigh_left", [-2, 20, 0], [[-3.7, 21, -2.6, 3.4, 2, 5.2, 5], [-3.4, 24, -2.6, 2.8, 2, 5.2, 3], [-3.7, 27, -2.6, 3.4, 2, 5.2, 5]]);
      feature("spring_thigh_right", [2, 20, 0], [[0.3, 21, -2.6, 3.4, 2, 5.2, 5], [0.6, 24, -2.6, 2.8, 2, 5.2, 3], [0.3, 27, -2.6, 3.4, 2, 5.2, 5]]);
      feature("jump_spurs", [0, 0, 0], [[-4, 8, 1, 2, 4, 3, 2], [2, 8, 1, 2, 4, 3, 2]]);
      break;
    case "beetle":
      feature("mandibles", [0, 3, 0], [[-4, 4, -4.5, 1.8, 4, 2.5, 3], [2.2, 4, -4.5, 1.8, 4, 2.5, 3], [-1.3, 3, -5.1, 2.6, 1.3, 1.2, 4]], [0, 0, 0], "head");
      feature("shell_wings", [0, 0, 0], [[-5.5, 7, 1.8, 5, 10, 3.4, 5], [0.5, 7, 1.8, 5, 10, 3.4, 2]]);
      feature("horn", [0, 0, 0], [[-1, -4, -0.2, 2, 7, 2, 3]], [0, 0, 0], "head");
      break;
    case "mole":
      feature("burrow_tusks", [0, 3, 0], [[-3.1, 3, -4.8, 1.1, 3.6, 1.2, 4], [2, 3, -4.8, 1.1, 3.6, 1.2, 4], [-1.6, 4, -5.2, 3.2, 1.8, 1, 2]], [0, 0, 0], "head");
      feature("digging_plates", [0, 0, 0], [[-6.5, 9, -2.1, 3.1, 7, 4.4, 5], [3.4, 9, -2.1, 3.1, 7, 4.4, 5]]);
      break;
    case "raptor":
      feature("beak", [0, 3, 0], [[-2.2, 3, -6, 4.4, 2.8, 3, 3], [-1.2, 5, -5.3, 2.4, 1, 2, 4]], [0, 0, 0], "head");
      feature("feather_crown", [0, 1, 0], [[-3.7, -2, 0, 1.4, 4, 1.4, 2], [-1.2, -4, 0, 1.4, 6, 1.4, 3], [1.3, -2, 0, 1.4, 4, 1.4, 2]], [0, 0, 0], "head");
      feature("tail_quills", [0, 16, 2], [[-1.5, 14, 2, 3, 3, 8, 0], [-1, 15, 8, 2, 2, 6, 3]]);
      break;
    case "cosmic":
      feature("star_crown", [0, 1, 0], [[-1, -4, -0.4, 2, 6, 2.2, 3], [-4, -1, 0, 2.4, 2.4, 2.4, 6], [2, -1, 0, 2.4, 2.4, 2.4, 6]], [0, 0, 0], "head");
      feature("satellite_left", [-7, 11, 0], [[-8.3, 9.8, -0.8, 2.6, 2.6, 2.6, 3]], [0, 0, 30]);
      feature("satellite_right", [7, 11, 0], [[5.7, 9.8, -0.8, 2.6, 2.6, 2.6, 6]], [0, 0, -30]);
      break;
    case "mole":
      feature("digging_tusks", [0, 3, 0], [[-3.2, 3, -5, 1.2, 3.5, 1.4, 4], [2, 3, -5, 1.2, 3.5, 1.4, 4], [-1.5, 4, -5.5, 3, 2, 1.2, 2]], [0, 0, 0], "head");
      feature("claw_gauntlets", [-6, 17, 0], [[-6.4, 18, -3, 4, 4, 5.2, 1], [-6, 21, -4, 3.2, 2, 3, 4]]);
      break;
  }

  return {
    format_version: "1.12.0",
    "minecraft:geometry": [{
      description: {
        identifier: `geometry.${safeKey(creature[0])}`,
        texture_width: 64,
        texture_height: 64,
        visible_bounds_width: 2.6,
        visible_bounds_height: 3.5,
        visible_bounds_offset: [0, 1.2, 0],
      },
      bones,
    }],
  };
}

function makeAnimations() {
  return {
    format_version: "1.8.0",
    animations: {
      "animation.creature.idle": {
        loop: true,
        animation_length: 2,
        bones: {
          body: { position: { "0.0": [0, 0, 0], "1.0": [0, 0.18, 0], "2.0": [0, 0, 0] } },
          head: { rotation: { "0.0": [0, 0, 0], "1.0": [0, 1.5, 0], "2.0": [0, 0, 0] } },
          left_arm: { rotation: { "0.0": [0, 0, 1], "1.0": [0, 0, -1], "2.0": [0, 0, 1] } },
          right_arm: { rotation: { "0.0": [0, 0, -1], "1.0": [0, 0, 1], "2.0": [0, 0, -1] } },
        },
      },
      "animation.creature.walk": {
        loop: true,
        animation_length: 1,
        bones: {
          left_arm: { rotation: { "0.0": [0, 0, 16], "0.5": [0, 0, -16], "1.0": [0, 0, 16] } },
          right_arm: { rotation: { "0.0": [0, 0, -16], "0.5": [0, 0, 16], "1.0": [0, 0, -16] } },
          left_leg: { rotation: { "0.0": [20, 0, 0], "0.5": [-20, 0, 0], "1.0": [20, 0, 0] } },
          right_leg: { rotation: { "0.0": [-20, 0, 0], "0.5": [20, 0, 0], "1.0": [-20, 0, 0] } },
          body: { position: { "0.0": [0, 0, 0], "0.25": [0, 0.35, 0], "0.5": [0, 0, 0], "0.75": [0, 0.35, 0], "1.0": [0, 0, 0] } },
        },
      },
    },
  };
}

for (let id = 0; id < creatures.length; id++) {
  const creature = creatures[id];
  const key = safeKey(creature[0]);
  const modelPath = join(root, "geckolib", "models", "creatures", `${key}.geo.json`);
  const texturePath = join(root, "textures", "entity", "creatures", `${key}.png`);
  await mkdir(dirname(modelPath), { recursive: true });
  await mkdir(dirname(texturePath), { recursive: true });
  await writeFile(modelPath, `${JSON.stringify(makeModel(creature, id), null, 2)}\n`);
  await writeFile(texturePath, makeTexture(creature, id));
}

const animationPath = join(root, "geckolib", "animations", "creatures", "shared.animation.json");
await mkdir(dirname(animationPath), { recursive: true });
await writeFile(animationPath, `${JSON.stringify(makeAnimations(), null, 2)}\n`);
console.log(`Generated ${creatures.length} original creature models and textures.`);

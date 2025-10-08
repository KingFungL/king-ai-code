export enum CodeGenTypeEnum {
  HTML = 'html',
  MULTI_FILE = 'multi_file',
  VUE_PROJECT = 'vue_project',
}

export const formatCodeGenType = (type: string | undefined): string => {
  if (!type) return CodeGenTypeEnum.MULTI_FILE
  const t = type.toLowerCase()
  if (t === CodeGenTypeEnum.HTML) return CodeGenTypeEnum.HTML
  if (t === CodeGenTypeEnum.VUE_PROJECT) return CodeGenTypeEnum.VUE_PROJECT
  return CodeGenTypeEnum.MULTI_FILE
}



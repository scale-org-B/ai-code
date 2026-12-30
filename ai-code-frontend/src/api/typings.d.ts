declare namespace API {
  type App = {
    id?: number
    appName?: string
    cover?: string
    initPrompt?: string
    codeGenType?: string
    deployKey?: string
    deployedTime?: string
    priority?: number
    userId?: number
    editTime?: string
    createTime?: string
    updateTime?: string
    isDelete?: number
    isPublic?: number
    isTeam?: number
  }

  type AppAddRequest = {
    initPrompt?: string
  }

  type AppDeployRequest = {
    appId?: string
  }

  type AppQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    id?: number
    appName?: string
    codeGenType?: string
    userId?: number
    priority?: number
    initPrompt?: string
    isPublic?: number
    isTeam?: number
  }

  type AppTeamCreateRequest = {
    appId?: string
    userId?: number | string
  }

  type AppTeamInviteRequest = {
    appId?: string
    userId?: string | number
  }

  type AppTeamMemberQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    appId?: string
  }

  type AppTeamMemberVO = {
    userId?: number
    userAccount?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
    joinTime?: string
    appRole?: string
  }

  type AppTeamQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    appName?: string
    userId?: number
  }

  type AppTeamRemoveRequest = {
    appId?: string
    userId?: number
  }

  type AppUpdateRequest = {
    id?: string
    appName?: string
    cover?: string
    priority?: number
    isPublic?: number
  }

  type AppVO = {
    id?: string
    appName?: string
    cover?: string
    codeGenType?: string
    deployKey?: string
    deployedTime?: string
    priority?: number
    userId?: number
    isTeam?: number
    initPrompt?: string
    isPublic?: number
    createTime?: string
    updateTime?: string
    permissionList?: string[]
    user?: UserVO
  }

  // 精选应用详情：在 AppVO 的基础上包含点赞数
  type AppThumbDetailVO = AppVO & {
    thumbCount?: number
  }


  type BaseResponseApp = {
    code?: number
    data?: App
    message?: string
  }

  type BaseResponseAppVO = {
    code?: number
    data?: AppVO
    message?: string
  }

  type BaseResponseOpsDashboardVO = {
    code?: number
    data?: OpsDashboardVO
    message?: string
  }

  type BaseResponsePageGenerationTaskHistoryVO = {
    code?: number
    data?: PageGenerationTaskHistoryVO
    message?: string
  }

  type BaseResponseBoolean = {
    code?: number
    data?: boolean
    message?: string
  }

  type BaseResponseListAppTeamMemberVO = {
    code?: number
    data?: AppTeamMemberVO[]
    message?: string
  }

  type BaseResponseLoginUserVO = {
    code?: number
    data?: LoginUserVO
    message?: string
  }

  type BaseResponseLong = {
    code?: number
    data?: number
    message?: string
  }

  type BaseResponsePageAppTeamMemberVO = {
    code?: number
    data?: PageAppTeamMemberVO
    message?: string
  }

  type BaseResponsePageAppVO = {
    code?: number
    data?: PageAppVO
    message?: string
  }

  type BaseResponsePageAppThumbDetailVO = {
    code?: number
    data?: PageAppThumbDetailVO
    message?: string
  }

  type BaseResponsePageChatHistoryVO = {
    code?: number
    data?: PageChatHistoryVO
    message?: string
  }

  type BaseResponsePageUserVO = {
    code?: number
    data?: PageUserVO
    message?: string
  }

  type BaseResponseString = {
    code?: number
    data?: string
    message?: string
  }

  type BaseResponseStringArray = {
    code?: number
    data?: string[]
    message?: string
  }

  type BaseResponseAppThumbVOArray = {
    code?: number
    data?: AppThumbVO[]
    message?: string
  }

  type BaseResponseUser = {
    code?: number
    data?: User
    message?: string
  }

  type BaseResponseUserVO = {
    code?: number
    data?: UserVO
    message?: string
  }

  type cancelCodeGenerationParams = {
    appId: string
  }

  type ChatHistoryQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    id?: number
    message?: string
    messageType?: string
    appId?: string
    userId?: number
    lastCreateTime?: string
  }

  type ChatHistoryVO = {
    id?: number
    message?: string
    messageType?: string
    appId?: string
    userName?: string
    createTime?: string
    updateTime?: string
    status?: number
    type?: string // 消息类型：text-文字，image-图片
  }

  type ChatToGenCodeRequest = {
    appId?: string
    message?: string
    image?: string[]
  }

  type deleteImageParams = {
    imageUrl: string
  }

  type DeleteRequest = {
    id?: string | number
  }

  type downloadAppCodeParams = {
    appId: string
  }

  type getAppByIdAdminParams = {
    id: number
  }

  type getAppByIdParams = {
    appId: string
  }

  type getAppTeamMembersParams = {
    appId: string | number
  }

  type getUserByIdParams = {
    id: number
  }

  type getUserVOByIdParams = {
    id?: number
    userAccount?: string
  }

  type listAppChatHistoryParams = {
    appId: string
    pageSize?: number
    lastCreateTime?: string
  }

  type LoginUserVO = {
    id?: number
    userAccount?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
    createTime?: string
    updateTime?: string
  }

  type OpsDashboardVO = {
    totalAppCount?: number
    deployedAppCount?: number
    publicAppCount?: number
    teamAppCount?: number
    activeGenerationTaskCount?: number
    deployedRate?: number
    publicRate?: number
    teamRate?: number
    codeGenTypeStats?: CodeGenTypeStat[]
    healthSignals?: HealthSignal[]
    activeGenerationTasks?: ActiveGenerationTask[]
    recentGenerationTaskHistories?: GenerationTaskHistoryVO[]
    javaVersion?: string
    osName?: string
    serverTime?: string
  }

  type CodeGenTypeStat = {
    code?: string
    name?: string
    count?: number
  }

  type HealthSignal = {
    level?: string
    title?: string
    valueText?: string
    description?: string
  }

  type ActiveGenerationTask = {
    appId?: string
    taskType?: string
    userId?: string
    startTimeMillis?: number
    runningSeconds?: number
    partialContentLength?: number
    attentionRequired?: boolean
  }

  type GenerationTaskHistoryQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    appId?: string | number
    userId?: string | number
    taskType?: string
    status?: string
    startTimeFrom?: string
    startTimeTo?: string
  }

  type GenerationTaskHistoryVO = {
    id?: string
    appId?: string
    userId?: string
    taskType?: string
    status?: string
    startTime?: string
    finishTime?: string
    durationSeconds?: number
    partialContentLength?: number
    errorMessage?: string
  }

  type PageGenerationTaskHistoryVO = {
    records?: GenerationTaskHistoryVO[]
    pageNumber?: number
    pageSize?: number
    totalPage?: number
    totalRow?: number
    optimizeCountQuery?: boolean
  }

  type PageAppTeamMemberVO = {
    records?: AppTeamMemberVO[]
    pageNumber?: number
    pageSize?: number
    totalPage?: number
    totalRow?: number
    optimizeCountQuery?: boolean
  }

  type PageAppVO = {
    records?: AppVO[]
    pageNumber?: number
    pageSize?: number
    totalPage?: number
    totalRow?: number
    optimizeCountQuery?: boolean
  }

  type PageAppThumbDetailVO = {
    records?: AppThumbDetailVO[]
    pageNumber?: number
    pageSize?: number
    totalPage?: number
    totalRow?: number
    optimizeCountQuery?: boolean
  }

  type PageChatHistoryVO = {
    records?: ChatHistoryVO[]
    pageNumber?: number
    pageSize?: number
    totalPage?: number
    totalRow?: number
    optimizeCountQuery?: boolean
  }

  type PageUserVO = {
    records?: UserVO[]
    pageNumber?: number
    pageSize?: number
    totalPage?: number
    totalRow?: number
    optimizeCountQuery?: boolean
  }

  type ServerSentEventString = true

  type serveStaticResourceParams = {
    deployKey: string
  }

  type uploadImagesParams = {
    files: string[]
  }

  type User = {
    id?: number
    userAccount?: string
    userPassword?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
    editTime?: string
    createTime?: string
    updateTime?: string
    isDelete?: number
  }

  type UserAddRequest = {
    userName?: string
    userAccount?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
  }

  type UserLoginRequest = {
    userAccount?: string
    userPassword?: string
    verifyCode?: string
  }

  type UserQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    id?: number
    userName?: string
    userAccount?: string
    userProfile?: string
    userRole?: string
  }

  type UserRegisterRequest = {
    userAccount?: string
    userPassword?: string
    checkPassword?: string
  }

  type UserUpdateRequest = {
    id?: string | number
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
  }

  type UserVO = {
    id?: string | number
    userAccount?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
  }

  type AppThumbVO = {
    appId?: string
    appName?: string
    thumbCount?: number
  }

  type PageAppThumbVO = {
    records?: AppThumbVO[]
    pageNumber?: number
    pageSize?: number
    totalPage?: number
    totalRow?: number
    optimizeCountQuery?: boolean
  }

  type appThumbPageParams = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
  }

  type likeAppParams = {
    appId: string | number
  }

  type unlikeAppParams = {
    appId: string | number
  }

  type isUserLikedAppParams = {
    appId: string | number
  }
}

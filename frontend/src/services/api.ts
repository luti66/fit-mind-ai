import type {
  AgentContext,
  AgentReview,
  ChatResponse,
  DailyPlan,
  DailyTask,
  HealthSummary,
  WeeklyReport
} from '@/types/domain';


/**
 * FitMind API Client
 *
 * Production:
 * VITE_API_BASE_URL=https://xxx.ngrok-free.dev/api
 *
 * Development:
 * /api -> vite proxy -> localhost:8080/api
 */

const baseURL: string =
  import.meta.env.VITE_API_BASE_URL || '/api';



/**
 * 普通接口请求
 *
 * 支持:
 *
 * Spring Boot:
 * {
 *   success:true,
 *   data:{}
 * }
 *
 * 普通JSON:
 * {
 *   xxx:"xxx"
 * }
 *
 */
async function request<T>(
  path: string,
  init: RequestInit = {}
): Promise<T> {


  let response: Response;


  try {


    response = await fetch(
      `${baseURL}${path}`,
      {
        headers:{
          'Content-Type':'application/json',

          'ngrok-skip-browser-warning': 'true'

        },
        ...init
      }
    );


  } catch(error) {


    throw new Error(
      `无法连接后端服务（${baseURL}）`
    );


  }



  let body:any = null;



  try {


    body = await response.json();


  } catch {


    throw new Error(
      '接口返回不是JSON格式'
    );


  }



  /**
   * 调试接口返回
   */
  console.log(
    '[API]',
    path,
    body
  );



  /**
   * HTTP错误
   */
  if(!response.ok){


    throw new Error(
      body?.message ||
      `HTTP ${response.status}`
    );


  }



  /**
   * Spring ApiResponse格式
   *
   * {
   *   success:true,
   *   data:{}
   * }
   */
  if(
    body &&
    body.success === true &&
    body.data !== undefined
  ){


    return body.data as T;


  }



  /**
   * 兼容普通JSON
   */
  return body as T;


}







/**
 * 健康数据
 */
export const metricsApi = {


  getSummary:()=>


    request<HealthSummary>(
      '/metrics/summary'
    )


};







/**
 * 今日训练计划
 */
export const planApi = {


  getTodayPlan:()=>


    request<DailyPlan>(
      '/plans/today'
    ),



  updateTask:(
    taskId:string,
    completed:boolean
  ) =>


    request<DailyTask>(
      `/plans/today/tasks/${encodeURIComponent(taskId)}`,
      {

        method:'PATCH',

        body:JSON.stringify({
          completed
        })

      }

    )


};







/**
 * 周报
 */
export const reportApi = {


  getWeeklyReport:()=>


    request<WeeklyReport>(
      '/reports/weekly/latest'
    )


};









/**
 * SSE流式聊天
 */
async function streamChat(
  message:string,
  onChunk:(delta:string)=>void,
  signal?:AbortSignal
):Promise<string>{



  const response =
    await fetch(
      `${baseURL}/agent/chat/stream`,
      {

        method:'POST',

        headers:{

          'Content-Type':
            'application/json',

          Accept:
            'text/event-stream',
             'ngrok-skip-browser-warning':'true'

        },


        body:JSON.stringify({
          message
        }),


        signal

      }

    );





  if(
    !response.ok ||
    !response.body
  ){


    const detail =
      await response.text()
        .catch(()=>'');



    throw new Error(
      `HTTP ${response.status} ${detail.slice(0,120)}`
    );


  }





  const reader =
    response.body.getReader();



  const decoder =
    new TextDecoder('utf-8');



  let buffer='';

  let full='';





  try {


    while(true){


      const {
        done,
        value
      } =
        await reader.read();



      if(done){

        break;

      }




      buffer +=
        decoder.decode(
          value,
          {
            stream:true
          }
        );




      const frames =
        buffer.split('\n\n');




      buffer =
        frames.pop() ?? '';




      for(
        const frame of frames
      ){


        const payload =
          parseSseFrame(frame);



        if(
          !payload ||
          payload === '[DONE]'
        ){

          continue;

        }



        full += payload;


        onChunk(payload);


      }


    }



  }finally{


    reader.releaseLock();


  }



  return full;


}







/**
 * SSE解析
 */
function parseSseFrame(
  frame:string
):string|null{


  const dataLines =
    frame
      .split('\n')
      .filter(
        line =>
          line.startsWith('data:')
      )
      .map(
        line =>
          line
            .slice(5)
            .trimStart()
      );



  if(
    dataLines.length===0
  ){

    return null;

  }



  return dataLines.join('\n');


}








/**
 * Agent接口
 */
export const agentApi = {



  getContext:()=>


    request<AgentContext>(
      '/agent/context'
    ),




  getDailyReview:()=>


    request<AgentReview>(
      '/agent/daily-review'
    ),




  chat:(
    message:string
  ) =>


    request<ChatResponse>(
      '/agent/chat',
      {

        method:'POST',

        body:JSON.stringify({
          message
        })

      }

    ),




  chatStream:(
    message:string,
    onChunk:(delta:string)=>void,
    signal?:AbortSignal
  ) =>


    streamChat(
      message,
      onChunk,
      signal
    )


};
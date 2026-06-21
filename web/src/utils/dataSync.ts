const EVENT='research-team:member-changed'
const channel=typeof BroadcastChannel!=='undefined'?new BroadcastChannel('research-team-data'):null

export function notifyMemberChanged(){window.dispatchEvent(new Event(EVENT));channel?.postMessage({type:'member-changed',at:Date.now()})}
export function subscribeMemberChanged(callback:()=>void){
  const local=()=>callback(),remote=(event:MessageEvent)=>{if(event.data?.type==='member-changed')callback()}
  window.addEventListener(EVENT,local);channel?.addEventListener('message',remote)
  return()=>{window.removeEventListener(EVENT,local);channel?.removeEventListener('message',remote)}
}

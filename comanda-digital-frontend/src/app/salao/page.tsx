import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("salao");
  return user?<Workstation area="salao" user={user}/>:<Retry/>;
}

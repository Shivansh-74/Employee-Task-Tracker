function toggleSidebar(){document.getElementById('sidebar').classList.toggle('open');}
function openHold(btn){
  var f=document.getElementById('holdForm');
  f.setAttribute('action','/tasks/'+btn.dataset.task+'/action');
  document.getElementById('holdTitle').textContent=btn.dataset.title;
  document.getElementById('holdRemark').value='';
  new bootstrap.Modal(document.getElementById('holdModal')).show();
}
setTimeout(function(){document.querySelectorAll('.alert-auto').forEach(function(a){a.style.transition='opacity .6s';a.style.opacity=0;setTimeout(function(){a.remove()},700)})},4500);
